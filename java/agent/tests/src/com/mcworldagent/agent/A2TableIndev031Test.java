// [Indev 战役批4a 2026-12-12，账本 §114] 原始 13 件静态入表对榫（Band A×2/B×2/C×9）。
// 取证=indev-031-batch-a.md §0-§2（逐件独立 javap 终审，MD5 分组证无同形捷径；
// F1 randSeed=h:J 假阳剔除=CreatedOn；0104/0110 runTick=d()V 改判；setMetaSilent
// Band C 无公开 nibble 写面=不存在级）。本批活体窗未跑=13 件全 status=fingerprint。
// 断言腿=带系断代槽矩阵+ops 键谱计数+hooks 六元组（RUN_TICK access 逐版断代）+
// 负腿（randSeedF/worldTimeF/difficultyF/setMetaSilentM 全 null；Band A/B 存盘/TE/
// entityType/explode/playSound/mcSetLevelM null；1459 itemStackClassG null；
// isDmgF 断代=0131；health U→V；setDead g→h→i；0104/0110 pitchF null）。
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

public class A2TableIndev031Test {
    static final String FP = "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/";
    // [种子持久化批 §128] 17 件 createdOnF=h 在册（§122③ 适用集=Indev 原始 16+高仿 0122-2251；
    // 本件集含 7 件，0125/0025 不在适用名单=负腿）。
    static final java.util.Set<String> SEEDPIN = new java.util.HashSet<String>(
            java.util.Arrays.asList(new String[] {
            "in-20100124-2310", "in-20100128-2304", "in-20100129-1452", "in-20100130",
            "in-20100131-2244", "in-20100201-2227", "in-20100202", "in-20100206-2103",
            "in-20100207-1101", "in-20100207-1703", "in-20100212-1622", "in-20100213",
            "in-20100214", "in-20100218-0016", "in-20100219", "in-20100223",
            "in-20100122-2251" }));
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

    static String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> rawJson(String id) {
        try {
            byte[] buf = java.nio.file.Files.readAllBytes(new File(FP + id + ".json").toPath());
            return A2TableTest.obj(A2TableTest.parseJson(new String(buf, "UTF-8")));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static VersionTable load(String id, String sha, int opsN, int hooksN) {
        VersionTable t = VersionRegistry.byVersionId(id);
        ok(t != null, id + " BY_ID");
        eq(id + " sha", sha, t.jarSha1);
        eq(id + " family", "G2", t.family);
        ok(VersionRegistry.byJarSha1(sha) == t, id + " BY_SHA1 same-object");
        Map j = rawJson(id);
        // 批4b 活体窗全 13 件转正（§115）：双态门=live 必带窗账 provenance，防裸改
        String st = str(j.get("status"));
        ok("fingerprint".equals(st) || "live".equals(st), id + " status in {fingerprint,live} got=" + st);
        if ("live".equals(st)) {
            ok(str(j.get("provenance")).contains("批4b 活体窗"), id + " live provenance missing 窗账");
        }
        eq(id + " ops keys", Integer.valueOf(opsN + (SEEDPIN.contains(id) ? 1 : 0)),
                Integer.valueOf(A2TableTest.obj(j.get("ops")).size()));
        // [种子持久化批 §128] createdOnF 双态：适用件=h 在册，非适用件=不钉负腿
        if (SEEDPIN.contains(id)) {
            eq(id + " createdOnF", "h", t.createdOnF);
        } else {
            ok(t.createdOnF == null, id + " createdOnF NOT pinned (非 §122 适用集)");
        }
        eq(id + " hooks size", Integer.valueOf(hooksN), Integer.valueOf(t.hookSpecs.size()));
        // 13 件全负腿：无持久种子/时间/难度 NBT（§106② 维持）+无公开 nibble 写面
        ok(t.randSeedF == null, id + " randSeedF NOT pinned (h=CreatedOn)");
        ok(t.worldTimeF == null, id + " worldTimeF NOT pinned (无 Time 键)");
        ok(t.difficultyF == null, id + " difficultyF NOT pinned (无面)");
        ok(t.setMetaSilentM == null, id + " setMetaSilentM NOT pinned (无公开写面)");
        ok(t.getLightM == null, id + " getLightM NOT pinned");
        ok(t.entityListLookupM == null, id + " entityListLookupM NOT pinned");
        ok(t.livingTextureF == null, id + " livingTextureF NOT pinned");
        // [§125 HUD 批] 旧「indev 无 F3 文本面」三负腿推翻（逐件 javap 实锤 font/settings/gate
        // 链在位）：Band C=正腿 n/w/d（bandCCommon），1459=正腿 m/p/b（早代形制），
        // 无 HUD_RENDER 钩件=负腿（bandABCommon）。
        return t;
    }

    // Band A/B 共用：World 基础四面+EntityMap+无存盘/TE/explode/entityType/playSound
    static void bandABCommon(String id, VersionTable t) {
        eq(id + " setBlockM", "b", t.setBlockM);
        eq(id + " light6M", "c", t.light6M);
        eq(id + " spawnEntityM", "a", t.spawnEntityM);
        eq(id + " setEntityDeadM", "b", t.setEntityDeadM);
        eq(id + " spawnXF", "d", t.spawnXF);
        eq(id + " spawnYF", "e", t.spawnYF);
        eq(id + " spawnZF", "f", t.spawnZF);
        eq(id + " setPosRotM", "a", t.setPosRotM);
        eq(id + " setPosRotDesc", "(FFFFF)V", t.setPosRotDesc);
        ok(t.pitchF == null, id + " pitchF NOT pinned (第 5 参弃写=无俯仰语义)");
        ok(t.getMetaM == null, id + " getMetaM NOT pinned (无元数据面)");
        ok(t.loaderSaveM == null, id + " loaderSaveM NOT pinned (无存盘)");
        ok(t.loaderLoadM == null, id + " loaderLoadM NOT pinned");
        ok(t.teGetM == null, id + " teGetM NOT pinned (无 TE)");
        ok(t.chestClassG == null, id + " chestClassG NOT pinned");
        ok(t.explodeM == null, id + " explodeM NOT pinned");
        ok(t.entityTypeM == null, id + " entityTypeM NOT pinned");
        ok(t.playSoundM == null, id + " playSoundM NOT pinned (无声学面)");
        ok(t.mcSetLevelM == null, id + " mcSetLevelM NOT pinned (setLevel=private)");
        // [§151 healthF 终审批] 旧「无 NBT 腿=未确认」负腿转正（断代字母面：
        // 0104×2=M / 0106+ 十三件=Q，逐件 javap hearts 段树对榫，tmp/hb0/pins_final.jsonl）
        eq(id + " healthF", id.equals("0104") ? "M" : "Q", t.healthF);
        ok(t.iframesF == null, id + " iframesF NOT pinned");
        // [§147 HUD 补钉批] 旧「无 HUD 钩带」负腿作废（§146① 翻案兑现）：五槽正腿
        eq(id + " hudPlayerF", "f", t.hudPlayerF);
        eq(id + " hudFontF", "m", t.hudFontF);
        eq(id + " hudSettingsF", "v", t.hudSettingsF);
        eq(id + " hudDebugGateF", id.equals("0104") ? "b" : "d", t.hudDebugGateF);
        eq(id + " hudPaintY0", Integer.valueOf(32), t.hudPaintY0); // [§147b] 22→32 空行纠案
        // [§142] Band 0 setter 形 mobs 补钉：mob=EL 具体类 a.a.d+双槽同钉
        eq(id + " mob", "net.minecraft.a.a.d", t.mobClasses.get("mob"));
        eq(id + " setAIM", "a", t.setAIM);
        eq(id + " aiLivingClassG", "net.minecraft.a.a.b", t.aiLivingClassG);
        ok(!t.hookSpecs.containsKey("SAVE_WORLD"), id + " SAVE_WORLD hook absent");
        // [§147] HUD_RENDER 转正腿（b.k a()V public final=17 单 RETURN EXIT，十五件恒）
        eq(id + " HUD_RENDER", "net/minecraft/client/b/k|a|()V|17|1|EXIT",
                t.hookSpecs.get("HUD_RENDER"));
        eq(id + " RUN_TICK", "net/minecraft/client/d|d|()V|2|1|ENTRY", t.hookSpecs.get("RUN_TICK"));
        eq(id + " LOAD_WORLD", "net/minecraft/client/d|a|(Lnet/minecraft/a/b/e;)V|2|1|ENTRY",
                t.hookSpecs.get("LOAD_WORLD"));
        eq(id + " GEN_SEED", "net/minecraft/a/b/b/a|a|(Ljava/lang/String;III)"
                + "Lnet/minecraft/a/b/e;|17|1|ENTRY_AND_RESULT", t.hookSpecs.get("GEN_SEED"));
    }

    static void bandCCommon(String id, VersionTable t, int opsN) {
        eq(id + " getBlockM", "c", t.getBlockM);
        eq(id + " getMetaM", "f", t.getMetaM);
        eq(id + " setBlockM", "b", t.setBlockM);
        eq(id + " light6M", "c", t.light6M);
        eq(id + " teGetM", "k", t.teGetM);
        eq(id + " teAddM", "a", t.teAddM);
        eq(id + " chestClassG", "net.minecraft.a.a.a.a.b", t.chestClassG);
        eq(id + " chestStacksF", "a", t.chestStacksF);
        eq(id + " displayGuiChestM", "a", t.displayGuiChestM);
        eq(id + " playerF", "w", t.playerF);
        eq(id + " spawnXF", "i", t.spawnXF);
        eq(id + " spawnYF", "j", t.spawnYF);
        eq(id + " spawnZF", "k", t.spawnZF);
        eq(id + " explodeM", "a", t.explodeM);
        eq(id + " spawnEntityM", "a", t.spawnEntityM);
        eq(id + " setEntityDeadM", "b", t.setEntityDeadM);
        eq(id + " entityTypeM", "c", t.entityTypeM);
        eq(id + " playSoundM", "a", t.playSoundM);
        eq(id + " worldEntityMapF", "p", t.worldEntityMapF);
        eq(id + " entityMapEntitiesF", "e", t.entityMapEntitiesF);
        eq(id + " worldGetEntitiesM", "a", t.worldGetEntitiesM);
        eq(id + " entityClassG", "net.minecraft.a.b.c", t.entityClassG);
        eq(id + " posYF", "h", t.posYF);
        eq(id + " posZF", "i", t.posZF);
        eq(id + " motXF", "j", t.motXF);
        eq(id + " motYF", "k", t.motYF);
        eq(id + " motZF", "l", t.motZF);
        eq(id + " yawF", "m", t.yawF);
        eq(id + " pitchF", "n", t.pitchF);
        eq(id + " iframesF", "K", t.iframesF);
        eq(id + " setPosRotM", "a", t.setPosRotM);
        eq(id + " setPosRotDesc", "(FFFFF)V", t.setPosRotDesc);
        eq(id + " entitySetSizeM", "a", t.entitySetSizeM);
        eq(id + " widthF", "v", t.widthF);
        eq(id + " heightF", "w", t.heightF);
        eq(id + " invF", "M", t.invF);
        eq(id + " invMainF", "a", t.invMainF);
        eq(id + " invCurF", "b", t.invCurF);
        eq(id + " invSizeM", "a", t.invSizeM);
        eq(id + " invGetM", "a", t.invGetM);
        eq(id + " invSetM", "a", t.invSetM);
        eq(id + " addStackM", "a", t.addStackM);
        eq(id + " iinventoryClassG", "net.minecraft.a.b", t.iinventoryClassG);
        eq(id + " isIdF", "c", t.isIdF);
        eq(id + " isCountF", "a", t.isCountF);
        eq(id + " itemsF", "b", t.itemsF);
        eq(id + " levelGenRandF", "i", t.levelGenRandF);
        eq(id + " noiseSeedLeg", Boolean.TRUE, t.noiseSeedLeg);
        eq(id + " mcSetLevelM", "a", t.mcSetLevelM);
        eq(id + " hudPlayerF", "f", t.hudPlayerF);
        // [§125 HUD 批] 三槽逐件 javap 定谳（0202 前带与 0206+ 同字母）
        eq(id + " hudFontF", "n", t.hudFontF);
        eq(id + " hudSettingsF", "w", t.hudSettingsF);
        eq(id + " hudDebugGateF", "d", t.hudDebugGateF);
        eq(id + " loaderSaveM", "a", t.loaderSaveM);
        eq(id + " loaderSaveDesc", "(Lnet/minecraft/a/a/f;Ljava/io/OutputStream;)V", t.loaderSaveDesc);
        eq(id + " loaderLoadM", "a", t.loaderLoadM);
        eq(id + " loaderLoadDesc", "(Ljava/io/InputStream;)Lnet/minecraft/a/a/f;", t.loaderLoadDesc);
        eq(id + " playerLoaderClassG", "net.minecraft.client.f", t.playerLoaderClassG);
        eq(id + " hooks LOAD_WORLD", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/f;)V|17|1|ENTRY",
                t.hookSpecs.get("LOAD_WORLD"));
        eq(id + " hooks SAVE_WORLD", "net/minecraft/a/a/a|a|(Lnet/minecraft/a/a/f;"
                + "Ljava/io/OutputStream;)V|17|1|ENTRY", t.hookSpecs.get("SAVE_WORLD"));
        eq(id + " hooks GEN_SEED", "net/minecraft/a/a/b/a|a|(Ljava/lang/String;III)"
                + "Lnet/minecraft/a/a/f;|17|1|ENTRY_AND_RESULT", t.hookSpecs.get("GEN_SEED"));
        eq(id + " mob", "net.minecraft.a.b.d", t.mobClasses.get("mob"));
    }

    // Band C 逐件断代槽：itemClass/itemStack/block 字母、blockBlocksListF、setDead、
    // health、isDmg、RUN_TICK access、HUD gui、itemEntity、mobs
    static void bandC(String id, String sha, int opsN, String itemCls, String itemStackCls,
            String blockCls, String blocksListF, String setDead, String health, String isDmg,
            int rtAccess, String gui, boolean namedMobs, boolean gate) {
        // [GateFix 批（账本 §117④⑤）] gate=件在 24 件名单：ops+1（mcWorldF）+hooks 6
        // （WORLD_GATE_BYPASS）；0125/0025 无闸特例=负断言腿。
        VersionTable t = load(id, sha, gate ? opsN + 1 : opsN, gate ? 6 : 5);
        bandCCommon(id, t, opsN);
        // [GateFix 批] WORLD_GATE_BYPASS=LOAD_WORLD 同件换 mode+mcWorldF=d；负件双负
        eq(id + " WORLD_GATE_BYPASS", gate
                ? "net/minecraft/client/d|a|(Lnet/minecraft/a/a/f;)V|17|1|PREFIX_INSTALL" : null,
                t.hookSpecs.get("WORLD_GATE_BYPASS"));
        eq(id + " mcWorldF", gate ? "d" : null, t.mcWorldF);
        eq(id + " itemClassG", "net.minecraft." + itemCls, t.itemClassG);
        eq(id + " itemStackClassG", "net.minecraft." + itemStackCls, t.itemStackClassG);
        eq(id + " blockClassG", "net.minecraft." + blockCls, t.blockClassG);
        eq(id + " blockBlocksListF", blocksListF, t.blockBlocksListF);
        eq(id + " entitySetDeadM", setDead, t.entitySetDeadM);
        eq(id + " healthF", health, t.healthF);
        eq(id + " isDmgF", isDmg, t.isDmgF);
        eq(id + " RUN_TICK", "net/minecraft/client/d|f|()V|" + rtAccess + "|1|ENTRY",
                t.hookSpecs.get("RUN_TICK"));
        eq(id + " HUD_RENDER", "net/minecraft/" + gui + "|a|(F)V|17|1|EXIT",
                t.hookSpecs.get("HUD_RENDER"));
        // [§125 HUD 批] 列底断代：client/b 带原版调试列底=y12→y0=32；client/c 带列底=y22/32→默认 42
        eq(id + " hudPaintY0", gui.startsWith("client/b") ? Integer.valueOf(32) : null,
                t.hudPaintY0);
        eq(id + " itemEntityG", namedMobs ? "net.minecraft.a.b.b.b" : "net.minecraft.a.b.a.b",
                t.itemEntityG);
        eq(id + " tnt", namedMobs ? "net.minecraft.a.b.b.a" : "net.minecraft.a.b.a.a",
                t.mobClasses.get("tnt"));
        eq(id + " mobs size", Integer.valueOf(namedMobs ? 6 : 2),
                Integer.valueOf(t.mobClasses.size()));
        if (namedMobs) {
            eq(id + " spider", "net.minecraft.a.b.a.a", t.mobClasses.get("spider"));
            eq(id + " skeleton", "net.minecraft.a.b.a.b", t.mobClasses.get("skeleton"));
            eq(id + " creeper", "net.minecraft.a.b.a.c", t.mobClasses.get("creeper"));
            eq(id + " zombie", "net.minecraft.a.b.a.d", t.mobClasses.get("zombie"));
        }
        // [§141/gap318] spawn AI 挂接双槽（Band C 九件全钉，金标准=逐件 javap 直证）
        eq(id + " setAIM", "a", t.setAIM);
        eq(id + " aiLivingClassG", "net.minecraft.a.b.b", t.aiLivingClassG);
    }

    public static void main(String[] args) {
        // ---- Band A（1223×2）----
        VersionTable t1459 = load("in-20091223-1459", "94ee2e7aa7d093fa8dfc684baa8bd8afe002580f", 24, 3);
        eq("1459 getBlockM", "b", t1459.getBlockM);
        eq("1459 playerF", "n", t1459.playerF);
        eq("1459 worldEntityMapF", "i", t1459.worldEntityMapF);
        eq("1459 entityMapEntitiesF", "g", t1459.entityMapEntitiesF);
        eq("1459 entityClassG", "net.minecraft.a.b.c", t1459.entityClassG);
        eq("1459 posXF", "q", t1459.posXF);
        eq("1459 posYF", "r", t1459.posYF);
        eq("1459 posZF", "s", t1459.posZF);
        eq("1459 motXF", "t", t1459.motXF);
        eq("1459 motZF", "v", t1459.motZF);
        eq("1459 yawF", "w", t1459.yawF);
        eq("1459 pitchF", "x", t1459.pitchF);
        ok(t1459.setPosRotM == null, "1459 setPosRotM NOT pinned (a(FFF)V 仅位置)");
        ok(t1459.setPosRotDesc == null, "1459 setPosRotDesc NOT pinned");
        ok(t1459.itemStackClassG == null, "1459 itemStackClassG NOT pinned (InventoryPlayer=int[]×3)");
        ok(t1459.invF == null, "1459 invF NOT pinned");
        eq("1459 RUN_TICK", "net/minecraft/client/e|d|()V|2|1|ENTRY", t1459.hookSpecs.get("RUN_TICK"));
        eq("1459 LOAD_WORLD", "net/minecraft/client/e|a|(Lnet/minecraft/a/a/a;)V|2|1|ENTRY",
                t1459.hookSpecs.get("LOAD_WORLD"));
        eq("1459 HUD_RENDER", "net/minecraft/client/d/d|a|(F)V|17|1|EXIT",
                t1459.hookSpecs.get("HUD_RENDER"));
        // [§125 HUD 批] 早代形制三槽（client/e 宿主，逐件 javap 定谳）
        eq("1459 hudFontF", "m", t1459.hudFontF);
        eq("1459 hudSettingsF", "p", t1459.hudSettingsF);
        eq("1459 hudDebugGateF", "b", t1459.hudDebugGateF);
        eq("1459 hudPaintY0", Integer.valueOf(32), t1459.hudPaintY0);
        ok(!t1459.hookSpecs.containsKey("SAVE_WORLD"), "1459 SAVE_WORLD hook absent");
        ok(!t1459.hookSpecs.containsKey("GEN_SEED"), "1459 GEN_SEED hook absent");
        ok(t1459.mobClasses.isEmpty(), "1459 mobs EMPTY");

        VersionTable t1231 = load("in-20091231-2255", "3161652a6835c61817fda6fe13245c57528ed418", 26, 2);
        eq("1231 getBlockM", "b", t1231.getBlockM);
        eq("1231 playerF", "n", t1231.playerF);
        eq("1231 worldEntityMapF", "i", t1231.worldEntityMapF);
        eq("1231 entityMapEntitiesF", "g", t1231.entityMapEntitiesF);
        eq("1231 posXF", "q", t1231.posXF);
        eq("1231 yawF", "w", t1231.yawF);
        eq("1231 pitchF", "x", t1231.pitchF);
        ok(t1231.setPosRotM == null, "1231 setPosRotM NOT pinned");
        eq("1231 itemStackClassG", "net.minecraft.a.b.b.c", t1231.itemStackClassG);
        eq("1231 isIdF", "c", t1231.isIdF);
        eq("1231 isCountF", "a", t1231.isCountF);
        ok(t1231.isDmgF == null, "1231 isDmgF NOT pinned (无 NBT 面)");
        eq("1231 invF", "a", t1231.invF);
        eq("1231 invMainF", "a", t1231.invMainF);
        eq("1231 invCurF", "b", t1231.invCurF);
        ok(t1231.addStackM == null, "1231 addStackM NOT pinned (无加法腿)");
        eq("1231 RUN_TICK", "net/minecraft/client/e|d|()V|2|1|ENTRY", t1231.hookSpecs.get("RUN_TICK"));
        eq("1231 LOAD_WORLD", "net/minecraft/client/e|a|(Lnet/minecraft/a/a/a;)V|2|1|ENTRY",
                t1231.hookSpecs.get("LOAD_WORLD"));
        ok(!t1231.hookSpecs.containsKey("HUD_RENDER"), "1231 HUD_RENDER hook absent (无 GuiIngame)");
        ok(t1231.mobClasses.isEmpty(), "1231 mobs EMPTY");

        // ---- Band B（0104/0110）----
        VersionTable t0104 = load("in-20100104-2258", "38958105bfe0f7064b3c4996905cb6978d4d4b0b", 48, 6);
        bandABCommon("0104", t0104);
        eq("0104 getBlockM", "b", t0104.getBlockM);
        eq("0104 playerF", "n", t0104.playerF);
        eq("0104 worldEntityMapF", "i", t0104.worldEntityMapF);
        eq("0104 entityMapEntitiesF", "e", t0104.entityMapEntitiesF);
        eq("0104 entityClassG", "net.minecraft.a.a.c", t0104.entityClassG);
        eq("0104 posXF", "f", t0104.posXF);
        eq("0104 motXF", "i", t0104.motXF);
        eq("0104 yawF", "l", t0104.yawF);
        eq("0104 itemStackClassG", "net.minecraft.a.a.b.a", t0104.itemStackClassG);
        eq("0104 invF", "F", t0104.invF);
        eq("0104 eiItemF", "H", t0104.eiItemF);
        eq("0104 itemEntityG", "net.minecraft.a.a.a.b", t0104.itemEntityG);
        eq("0104 levelGenRandF", "e", t0104.levelGenRandF);
        eq("0104 noiseSeedLeg", Boolean.TRUE, t0104.noiseSeedLeg);
        ok(t0104.addStackM == null, "0104 addStackM NOT pinned");
        // [§139] 0104 代边界断代：仅 waterLevel=j，ground/fluid 字段缺位（树+javap 双证）
        eq("0104 envWaterF", "j", t0104.envWaterF);
        ok(t0104.envGroundF == null, "0104 envGroundF NOT pinned (同代无字段)");
        ok(t0104.envFluidF == null, "0104 envFluidF NOT pinned (同代无字段)");
        // [§143] 0104 代颜色三键=k/l/m（ctor 条件初始化腿+消费腿双证，0104 树 tiny 对照）
        eq("0104 envSkyColorF", "k", t0104.envSkyColorF);
        eq("0104 envFogColorF", "l", t0104.envFogColorF);
        eq("0104 envCloudColorF", "m", t0104.envCloudColorF);

        VersionTable t0110 = load("in-20100110", "a0b58472ebf12f7e562b09b8a51dcb4cacc57005", 52, 6);
        bandABCommon("0110", t0110);
        eq("0110 getBlockM", "c", t0110.getBlockM);
        eq("0110 playerF", "q", t0110.playerF);
        eq("0110 worldEntityMapF", "j", t0110.worldEntityMapF);
        eq("0110 entityClassG", "net.minecraft.a.a.c", t0110.entityClassG);
        eq("0110 posXF", "f", t0110.posXF);
        eq("0110 yawF", "l", t0110.yawF);
        eq("0110 itemStackClassG", "net.minecraft.a.d.d", t0110.itemStackClassG);
        eq("0110 invF", "I", t0110.invF);
        eq("0110 eiItemF", "K", t0110.eiItemF);
        eq("0110 itemEntityG", "net.minecraft.a.a.a.b", t0110.itemEntityG);
        eq("0110 levelGenRandF", "i", t0110.levelGenRandF);
        eq("0110 addStackM", "a", t0110.addStackM);
        // [§139] 边界三键宿主（逐件 javap 三证，本件=原始锚+0110 树 tiny 对照）
        eq("0110 envGroundF", "l", t0110.envGroundF);
        eq("0110 envWaterF", "k", t0110.envWaterF);
        eq("0110 envFluidF", "h", t0110.envFluidF);
        eq("0110 envCloudF", "m", t0110.envCloudF); // [§140]
        // [§143] 颜色三键=n/o/p（13 件形制；o=Fog/p=Cloud 翻案正名）
        eq("0110 envSkyColorF", "n", t0110.envSkyColorF);
        eq("0110 envFogColorF", "o", t0110.envFogColorF);
        eq("0110 envCloudColorF", "p", t0110.envCloudColorF);

        // ---- Band C（0124+ 九件）----
        // itemCls/itemStackCls/blockCls 省 net.minecraft. 前缀；gui 省 net/minecraft/ 前缀
        bandC("in-20100124-2310", "2cd03bcfc26c95bcf31b5d5e1d4dda7dc071ca6a", 70,
                "a.d.d", "a.d.e", "a.a.a.p", "d", "g", "U", null, 2, "client/b/m", false, true);
        // 0125=GateFix 批终审真无闸特例（setLevel 体 offset 0 原生无条件 putfield d，
        // 案卷「0025 唯一无闸」句推翻）：gate=false 负断言。
        bandC("in-20100125", "baf0c7b1e231f0984e1c35e27f38eea2743f8ee2", 70,
                "a.d.d", "a.d.e", "a.a.a.p", "d", "g", "U", null, 2, "client/b/m", false, false);
        bandC("in-20100128-2304", "3f2418f906d438b26ae6c9dbbadf3942f5845504", 70,
                "a.c.g", "a.c.h", "a.a.a.q", "d", "g", "U", null, 2, "client/b/q", false, true);
        bandC("in-20100129-1452", "03b858d31c090b629f406aa1d548ac7b25341f02", 70,
                "a.c.g", "a.c.h", "a.a.a.q", "d", "g", "U", null, 2, "client/b/q", false, true);
        bandC("in-20100130", "c871e820d5356b88b3ad854789162f8b9227c80c", 70,
                "a.c.h", "a.c.i", "a.a.a.r", "d", "h", "U", null, 2, "client/b/n", false, true);
        bandC("in-20100131-2244", "3522a5de5641e90199b835e02f05aa0fb3d0ef5d", 71,
                "a.c.h", "a.c.i", "a.a.a.r", "d", "i", "V", "d", 2, "client/b/l", false, true);
        // 0025=案卷原判无闸件（不在 GateFix 24 件表范围）：gate=false 负断言。
        bandC("in-20100201-0025", "1f2ca31fc761207bcabc07f0cf4b725a9a3286e4", 71,
                "a.c.h", "a.c.i", "a.a.a.r", "d", "i", "V", "d", 2, "client/b/l", false, false);
        bandC("in-20100201-2227", "38d4df5132077ac60f0bdf67564f5fff4ee309e2", 71,
                "a.c.h", "a.c.i", "a.a.a.r", "c", "i", "V", "d", 2, "client/b/l", false, true);
        bandC("in-20100202", "b2abb22e001abf01ca7555ced5d6024350955d70", 70,
                "a.c.h", "a.c.i", "a.a.a.r", "c", "i", "V", "d", 2, "client/c/l", true, true);

        System.out.println("A2TableIndev031Test PASS checks=" + checks);
    }
}
