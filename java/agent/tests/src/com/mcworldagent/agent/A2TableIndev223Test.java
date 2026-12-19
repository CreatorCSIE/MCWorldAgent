// [Indev 战役批1 2026-12-09，账本 §108] in-20100223 旧 targets schema 档改写
// mca-runtime-v1 全谱对榫（B5 数据路线零 Java 表；取证=本 jar javap 独立终判，
// %TEMP%\mcaut\indevB1\NOTES.md §5。批2=活体窗，本件 status=fingerprint）。
// 判决腿：三翻案（entityMapClassG/emGridF/observersF/getLightM 不钉+randSeedF
// 翻案=createTime）+ Indev 机制门八新槽装载 + GEN_SEED 白名单+钩组 fromTable 路。
package com.mcworldagent.agent;

public class A2TableIndev223Test {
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

    public static void main(String[] args) {
        String id = "in-20100223";
        String sha = "801ce486bb7fd1b43a56bc5d226dfb1370c08678";
        VersionTable t = VersionRegistry.byVersionId(id);
        ok(t != null, id + " BY_ID");
        eq(id + " sha", sha, t.jarSha1);
        eq(id + " family", "G2", t.family);
        ok(VersionRegistry.byJarSha1(sha) == t, id + " BY_SHA1 same-object");
        ok(VersionRegistry.activate(id), id + " activate");
        eq(id + " current", id, VersionRegistry.currentVersionId());

        // ---- World 面 ----
        eq(id + " getBlockM", "a", t.getBlockM);
        eq(id + " setBlockM", "b", t.setBlockM);
        eq(id + " getMetaM", "e", t.getMetaM);
        eq(id + " setMetaSilentM", "f", t.setMetaSilentM);
        eq(id + " light6M", "c", t.light6M);
        eq(id + " teGetM", "j", t.teGetM);
        eq(id + " teAddM", "a", t.teAddM);
        eq(id + " spawnEntityM", "a", t.spawnEntityM);
        eq(id + " setEntityDeadM", "b", t.setEntityDeadM);
        eq(id + " explodeM", "a", t.explodeM);
        eq(id + " playSoundM", "a", t.playSoundM);
        eq(id + " worldGetEntitiesM", "a", t.worldGetEntitiesM);
        eq(id + " worldTimeF", "D", t.worldTimeF);
        eq(id + " difficultyF", "E", t.difficultyF);
        eq(id + " spawnXF", "i", t.spawnXF);
        eq(id + " spawnYF", "j", t.spawnYF);
        eq(id + " spawnZF", "k", t.spawnZF);
        eq(id + " playerF", "y", t.playerF);
        // ---- 三翻案负腿（钉了=误触发 era 双轨/幻影槽）----
        ok(t.entityMapClassG == null, id + " entityMapClassG NOT pinned");
        ok(t.emGridF == null, id + " emGridF NOT pinned");
        ok(t.observersF == null, id + " observersF NOT pinned");
        ok(t.getLightM == null, id + " getLightM NOT pinned (d=getBlockIdByte)");
        ok(t.randSeedF == null, id + " randSeedF NOT pinned (h=createTime)");
        ok(t.entityListM == null, id + " entityListM NOT pinned (无 ()List 面)");
        ok(t.saveWorldM == null, id + " saveWorldM NOT pinned (游戏内 save 链零)");
        // give 面批2 补钉（javap 本 jar 独立核非借 0413）：Item=a.b.i items=b
        eq(id + " itemClassG", "net.minecraft.a.b.i", t.itemClassG);
        eq(id + " itemsF", "b", t.itemsF);
        // ---- entitylist Indev 通道（平表直读，分支置 era 前）----
        eq(id + " worldEntityMapF", "r", t.worldEntityMapF);
        eq(id + " entityMapEntitiesF", "e", t.entityMapEntitiesF);
        // ---- Entity 面（float 档判决）----
        eq(id + " entityClassG", "net.minecraft.a.c.b", t.entityClassG);
        eq(id + " setPosRotM", "b", t.setPosRotM);
        eq(id + " setPosRotDesc", "(FFFFF)V", t.setPosRotDesc);
        eq(id + " posXF", "h", t.posXF);
        eq(id + " posYF", "i", t.posYF);
        eq(id + " posZF", "j", t.posZF);
        eq(id + " motXF", "k", t.motXF);
        eq(id + " motYF", "l", t.motYF);
        eq(id + " motZF", "m", t.motZF);
        eq(id + " yawF", "n", t.yawF);
        eq(id + " pitchF", "o", t.pitchF);
        eq(id + " healthF", "W", t.healthF);
        eq(id + " iframesF", "L", t.iframesF);
        eq(id + " widthF", "w", t.widthF);
        eq(id + " heightF", "x", t.heightF);
        eq(id + " entitySetSizeM", "a", t.entitySetSizeM);
        eq(id + " entitySetDeadM", "k", t.entitySetDeadM);
        eq(id + " entityTypeM", "a", t.entityTypeM);
        eq(id + " livingTextureF", "V", t.livingTextureF);
        // ---- 物品栏/容器/TE ----
        eq(id + " invF", "b", t.invF);
        eq(id + " invMainF", "a", t.invMainF);
        eq(id + " invArmorF", "b", t.invArmorF);
        eq(id + " invCurF", "c", t.invCurF);
        eq(id + " addStackM", "a", t.addStackM);
        eq(id + " isCountF", "a", t.isCountF);
        eq(id + " isIdF", "c", t.isIdF);
        eq(id + " isDmgF", "d", t.isDmgF);
        eq(id + " itemStackClassG", "net.minecraft.a.b.k", t.itemStackClassG);
        eq(id + " blockClassG", "net.minecraft.a.a.b.x", t.blockClassG);
        eq(id + " blockBlocksListF", "c", t.blockBlocksListF);
        eq(id + " itemEntityG", "net.minecraft.a.c.c.b", t.itemEntityG);
        eq(id + " eiItemF", "a", t.eiItemF);
        eq(id + " chestClassG", "net.minecraft.a.a.b.a.c", t.chestClassG);
        eq(id + " chestStacksF", "e", t.chestStacksF);
        eq(id + " tileEntityFurnaceClassG", "net.minecraft.a.a.b.a.b", t.tileEntityFurnaceClassG);
        eq(id + " furnaceStacksF", "e", t.furnaceStacksF);
        eq(id + " teBurnF", "f", t.teBurnF);
        eq(id + " teCookF", "h", t.teCookF);
        eq(id + " furnaceBurnTotalF", "g", t.furnaceBurnTotalF);
        eq(id + " iinventoryClassG", "net.minecraft.a.b", t.iinventoryClassG);
        eq(id + " invSizeM", "a", t.invSizeM);
        eq(id + " invGetM", "a", t.invGetM);
        eq(id + " invSetM", "a", t.invSetM);
        eq(id + " displayGuiChestM", "a", t.displayGuiChestM);
        eq(id + " displayGuiFurnaceM", "a", t.displayGuiFurnaceM);
        // ---- HUD 四腿（本件核毕，client.p=Error 翻案后 settings=client.q 字段 w）----
        eq(id + " hudPlayerF", "f", t.hudPlayerF);
        eq(id + " hudFontF", "n", t.hudFontF);
        eq(id + " hudSettingsF", "w", t.hudSettingsF);
        eq(id + " hudDebugGateF", "d", t.hudDebugGateF);
        // ---- Indev 机制门八新槽 + 种子腿 ----
        eq(id + " levelGenRandF", "i", t.levelGenRandF);
        eq(id + " playerLoaderClassG", "net.minecraft.client.f", t.playerLoaderClassG);
        eq(id + " loaderSaveM", "a", t.loaderSaveM);
        eq(id + " loaderSaveDesc", "(Lnet/minecraft/a/a/g;Ljava/io/OutputStream;)V",
                t.loaderSaveDesc);
        eq(id + " loaderLoadM", "a", t.loaderLoadM);
        eq(id + " loaderLoadDesc", "(Ljava/io/InputStream;)Lnet/minecraft/a/a/g;",
                t.loaderLoadDesc);
        eq(id + " mcSetLevelM", "a", t.mcSetLevelM);
        eq(id + " noiseSeedLeg", Boolean.TRUE, t.noiseSeedLeg);
        eq(id + " createdOnF", "h", t.createdOnF); // [种子持久化批 §128]

        // ---- §159 pc-swap 十槽（试点 0223，本 jar javap 终审，账本二卷 §159）----
        eq(id + " capPcSwap", Boolean.TRUE, t.capPcSwap);
        eq(id + " pcFieldF", "a", t.pcFieldF);
        eq(id + " pcBaseG", "net.minecraft.client.d.a", t.pcBaseG);
        eq(id + " pcCreativeG", "net.minecraft.client.d.c", t.pcCreativeG);
        eq(id + " pcSPG", "net.minecraft.client.d.b", t.pcSPG);
        eq(id + " pcTestModeF", "b", t.pcTestModeF);
        eq(id + " pcMcRefF", "a", t.pcMcRefF);
        eq(id + " pcOnWorldChangeM", "a", t.pcOnWorldChangeM);
        eq(id + " pcOnWorldChangeDesc", "(Lnet/minecraft/a/a/g;)V", t.pcOnWorldChangeDesc);
        eq(id + " survivalWorldF", "z", t.survivalWorldF);
        // 试点门负腿：邻件未钉=op 响亮 UNSUPPORTED（禁借表，逐件随批）
        VersionTable tNeigh = VersionRegistry.byVersionId("in-20100213");
        ok(tNeigh != null && tNeigh.capPcSwap == null, "in-20100213 capPcSwap NOT pinned (pilot gate)");
        VersionTable tBeta = VersionRegistry.byVersionId("b1.8.1");
        ok(tBeta != null && tBeta.capPcSwap == null && Boolean.TRUE.equals(tBeta.capGamemode),
                "b1.8.1 capPcSwap NOT pinned + capGamemode 在册（D13 腿不受连坐）");

        // ---- mobs 八键（loadEntity -c ldc 终判件，禁借表独立核）----
        eq(id + " mobs size", Integer.valueOf(8), Integer.valueOf(t.mobClasses.size()));
        eq(id + " pig", "net.minecraft.a.c.b.c", t.mobClasses.get("pig"));
        eq(id + " sheep", "net.minecraft.a.c.b.b", t.mobClasses.get("sheep"));
        eq(id + " creeper", "net.minecraft.a.c.a.d", t.mobClasses.get("creeper"));
        eq(id + " skeleton", "net.minecraft.a.c.a.c", t.mobClasses.get("skeleton"));
        eq(id + " spider", "net.minecraft.a.c.a.b", t.mobClasses.get("spider"));
        eq(id + " zombie", "net.minecraft.a.c.a.f", t.mobClasses.get("zombie"));
        eq(id + " giant", "net.minecraft.a.c.a.a", t.mobClasses.get("giant"));
        eq(id + " tnt", "net.minecraft.a.c.c.a", t.mobClasses.get("tnt"));

        // ---- hooks 六键六元组全等（GateFix 批 +WORLD_GATE_BYPASS，账本 §117④⑤）----
        eq(id + " hooks size", Integer.valueOf(6), Integer.valueOf(t.hookSpecs.size()));
        eq(id + " WORLD_GATE_BYPASS", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/g;)V|17|1|PREFIX_INSTALL",
                t.hookSpecs.get("WORLD_GATE_BYPASS"));
        eq(id + " mcWorldF", "d", t.mcWorldF);
        eq(id + " RUN_TICK", "net/minecraft/client/d|f|()V|2|1|ENTRY",
                t.hookSpecs.get("RUN_TICK"));
        eq(id + " SAVE_WORLD", "net/minecraft/a/a/a|a|(Lnet/minecraft/a/a/g;"
                + "Ljava/io/OutputStream;)V|17|1|ENTRY", t.hookSpecs.get("SAVE_WORLD"));
        eq(id + " LOAD_WORLD", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/g;)V|17|1|ENTRY",
                t.hookSpecs.get("LOAD_WORLD"));
        eq(id + " HUD_RENDER", "net/minecraft/client/c/l|a|(F)V|17|1|EXIT",
                t.hookSpecs.get("HUD_RENDER"));
        eq(id + " GEN_SEED", "net/minecraft/a/a/c/a|a|(Ljava/lang/String;III)"
                + "Lnet/minecraft/a/a/g;|17|1|ENTRY_AND_RESULT", t.hookSpecs.get("GEN_SEED"));

        // ---- GEN_SEED 白名单+fromTable 钩组解析腿 ----
        ok(HookTargets.isKnownHookKey("GEN_SEED"), "GEN_SEED whitelist");
        ok("gen-seed".equals(HookTargets.hookIdOf("GEN_SEED")), "GEN_SEED hookId");
        HookTargets.activate(id);
        HookTargets.Target[] mc = HookTargets.forClass("net/minecraft/client/d");
        int runTick = 0;
        int loadWorld = 0;
        for (int i = 0; i < mc.length; i++) {
            if (HookTargets.RUN_TICK.equals(mc[i].hookId)) {
                runTick++;
            }
            if (HookTargets.LOAD_WORLD.equals(mc[i].hookId)) {
                loadWorld++;
            }
        }
        int gate = 0;
        for (int i = 0; i < mc.length; i++) {
            if (HookTargets.WORLD_GATE_BYPASS.equals(mc[i].hookId)) {
                gate++;
                ok(mc[i].injectMode == HookTargets.PREFIX_INSTALL
                        && "d".equals(mc[i].gateField)
                        && "(Lnet/minecraft/a/a/g;)V".equals(mc[i].desc),
                        "0223 GATE target PREFIX_INSTALL+gateField=d");
            }
        }
        ok(runTick == 1 && loadWorld == 1 && gate == 1, "0223 client.d RUN_TICK+LOAD_WORLD+GATE 三钩");
        HookTargets.Target[] sv = HookTargets.forClass("net/minecraft/a/a/a");
        ok(sv.length == 1 && HookTargets.SAVE_WORLD.equals(sv[0].hookId)
                && sv[0].injectMode == HookTargets.ENTRY
                && sv[0].access == 17 && sv[0].expectedHits == 1,
                "0223 LevelLoader SAVE_WORLD target");
        HookTargets.Target[] gs = HookTargets.forClass("net/minecraft/a/a/c/a");
        ok(gs.length == 1 && HookTargets.GEN_SEED.equals(gs[0].hookId)
                && gs[0].injectMode == HookTargets.ENTRY_AND_RESULT
                && gs[0].access == 17 && gs[0].expectedHits == 1,
                "0223 LevelGenerator GEN_SEED ENTRY_AND_RESULT target");
        HookTargets.Target[] hud = HookTargets.forClass("net/minecraft/client/c/l");
        ok(hud.length == 1 && HookTargets.HUD_RENDER.equals(hud[0].hookId)
                && hud[0].injectMode == HookTargets.EXIT, "0223 GuiIngame HUD_RENDER EXIT");
        // 跨组隔离：era 双轨类（0227 EntityMap=a.a.h）与 alpha 零钩
        ok(HookTargets.forClass("net/minecraft/a/a/h").length == 0, "0223 a.a.h zero-hook");
        ok(HookTargets.forClass("cn").length == 0, "0223 alpha cn zero-hook");

        // ---- 基线不回退腿：0413 件（Infdev 带）与 0227 件（era 带）原样 ----
        VersionTable t13 = VersionRegistry.byVersionId("inf-20100413");
        ok(t13 != null, "0413 JSON present");
        eq("0413 setPosRotDesc", "(DDDFF)V", t13.setPosRotDesc);
        ok(t13.entityMapEntitiesF == null, "0413 entityMapEntitiesF untouched");
        VersionTable t27 = VersionRegistry.byVersionId("inf-20100227");
        ok(t27 != null && t27.entityMapClassG != null, "0227 era 门不受连坐");
        System.out.println("A2TableIndev223Test PASS (" + checks + " checks)");
    }
}
