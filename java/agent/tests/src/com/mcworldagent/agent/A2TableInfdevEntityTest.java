// [L-34 A档entity批 2026-11-30] Infdev 0316~0325 四版实体面运行时指纹对榫
// （B5 数据路线=registry/fingerprints/inf-20100316/0320/0321/0325.json，零 Java 表；
// javap sig/code 转储+实 jar javap -c 逐槽核验；判决线=案卷 docs/research/campaign-ledger.md §25/§26：
// A档=spawn/entitylist/kill/tp 纯反射+引擎自 tick 自渲染，Giant=GIANT_CTOR 合成腿，
// 捕获腿=LOAD_WORLD a(World)V 单参 setter（六件无 saveWorld，SAVE_WORLD 钩不可挂）。
// 翻案腿：§22③"pos=h/i/j 六件全同"对 0316~0325 不成立——setPosRot 体实锤 g/h/i；
// 0321 runTick=f→g 漂移（新增 e()V 挤位，勿抄 0316/0320）；0316 World=a.a.e
// （账本"0313-0325 a.a.f"对 0316 证伪）；四件均无 EntityList 类（姊妹仓"0316
// EntityList 注册串"被实 jar 证伪）→entityTypeM=p；L-37 活体改判=p=纹理 getter
// （pig=/mob/pig.png 实锤，§30，键保留）。）
// [L-38 0321 Session Conflict 屏蔽模块批] SESSION_PING 四元断言+假 client.d 织入
// 端到端（b(d)V@0x1008 ENTRY 注入 E=ticksRan 本地续租，案卷 §31）。
// [L-43] 0316 方块面转正 a/b/d（jar -c=b(IIII)Z 自通知，§20"静默+缺 notify"翻正；
// 0320+ 三件维持 null）+L-42 冻结闸行为腿翻面（y=126 过闸直抵 invoke）。
package com.mcworldagent.agent;

public class A2TableInfdevEntityTest {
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

    /** {id, sha, World字母, playerF, entityListM, RUN_TICK名}。 */
    static final String[][] FOUR = {
        {"inf-20100316", "ad7b3cd706098ac05c7dba61dacb40bafcd47db6", "e", "a", "f", "f"},
        {"inf-20100320", "7f1c48fc6d61dd0cbfd41b84fb0b0a22944aa02c", "f", "a", "f", "f"},
        {"inf-20100321", "2c89471a81858d37ab0b01e042131878b6853b38", "f", "a", "f", "g"},
        {"inf-20100325", "99da3b55b4db292faca59824e3ec76bf53a7eae6", "g", "b", "g", "f"},
    };

    public static void main(String[] args) throws Exception {
        for (int i = 0; i < FOUR.length; i++) {
            String[] r = FOUR[i];
            String id = r[0];
            String wc = "(Lnet/minecraft/a/a/" + r[2] + ";)V";
            VersionTable t = VersionRegistry.byVersionId(id);
            ok(t != null, id + " BY_ID");
            eq(id + " sha", r[1], t.jarSha1);
            eq(id + " family", "G2", t.family);
            ok(VersionRegistry.byJarSha1(r[1]) == t, id + " BY_SHA1 same-object");
            ok(VersionRegistry.activate(id), id + " activate");
            eq(id + " current", id, VersionRegistry.currentVersionId());
            // ops 实体面钉值（四件同形段）
            eq(id + " entityClassG", "net.minecraft.a.c.b", t.entityClassG);
            eq(id + " setPosRotM", "b", t.setPosRotM);
            eq(id + " setPosRotDesc", "(DDDFF)V", t.setPosRotDesc);
            eq(id + " posXF", "g", t.posXF);
            eq(id + " posYF", "h", t.posYF);
            eq(id + " posZF", "i", t.posZF);
            eq(id + " motXF", "j", t.motXF);
            eq(id + " motYF", "k", t.motYF);
            eq(id + " motZF", "l", t.motZF);
            eq(id + " yawF", "m", t.yawF);
            eq(id + " pitchF", "n", t.pitchF);
            // [L-42] 冻结写闸表面对榫（案卷窗=0313~0316，0320 修复/0321+0325 守势）：
            // 仅 0316 钉 126，其余 null=不闸
            eq(id + " writeYMax", "inf-20100316".equals(id)
                    ? Integer.valueOf(126) : null, t.writeYMax);
            // [L-43] 方块面仅 0316 转正（a/b/d，jar -c=b(IIII)Z 自通知）；
            // [L-58 放置接入批] 0320+ 三件翻案转正：setBlockM=c（c(IIII)Z=setBlockWithNotify
            // 等价=onItemUse 写块调用点 javap -c 实锤，a(IIII)Z=裸腿留档不取）、
            // getBlockM=a（同调用点）；[L-59 op面盘点批] getMetaM=d 四件全转正
            // （javap -c 实锤 World.d(III)I→Chunk.b(III)I→NibbleArray.a(III)I=data 半字节读，
            // 0316 同形；0320/0321/0325 越界返回 0 vs 0316 返回 15=形制差不影响语义，账本 §59）。
            eq(id + " getBlockM", "a", t.getBlockM);
            eq(id + " setBlockM", "inf-20100316".equals(id) ? "b" : "c", t.setBlockM);
            eq(id + " getMetaM", "d", t.getMetaM);
            eq(id + " healthF", "W", t.healthF);
            eq(id + " spawnEntityM", "a", t.spawnEntityM);
            eq(id + " setEntityDeadM", "b", t.setEntityDeadM);
            eq(id + " entityTypeM", "p", t.entityTypeM);
            // 断代段：World 字母/playerF/entityListM 逐版钉
            eq(id + " playerF", r[3], t.playerF);
            eq(id + " entityListM", r[4], t.entityListM);
            // 部分画像负判决（缺键=null=UNSUPPORTED 响亮）
            eq(id + " saveWorldM null", null, t.saveWorldM);
            eq(id + " entityListClassG null", null, t.entityListClassG);
            eq(id + " entityListLookupM null", null, t.entityListLookupM);
            // getBlockM null 判决上移至 [L-43] 条件块（0316 已钉 a/b/d，余三件维持 null）
            // [L-46] saveexport 面转正（§39 钉表）：worldTimeF=0316/0320/0321 j、0325 l；
            // spawnXF=0325 f/余 e；providerF=0325 u/余 q；chunk 面四件同形 blocks=b
            eq(id + " worldTimeF", id.equals("inf-20100325") ? "l" : "j", t.worldTimeF);
            eq(id + " spawnXF", id.equals("inf-20100325") ? "f" : "e", t.spawnXF);
            eq(id + " providerF", id.equals("inf-20100325") ? "u" : "q", t.providerF);
            // [getinfo 种子源批] difficultyF 转正（§53 树+字节码双实锤：Minecraft
            // `theWorld.difficultySetting=options.difficulty` 唯一 World int 写腿
            // javap -c 1045:putfield；六件全 public int；消费面=EntityMob 抹杀/
            // EntityPlayer 和平回血）。0316/0320/0321=b、0325=c。
            eq(id + " difficultyF", id.equals("inf-20100325") ? "c" : "b", t.difficultyF);
            eq(id + " noiseSeedLeg", Boolean.TRUE, t.noiseSeedLeg);
            eq(id + " chunkBlocksF", "b", t.chunkBlocksF);
            eq(id + " iframesF null", null, t.iframesF);
            // hooks：四钩（RUN_TICK+LOAD_WORLD+GIANT_CTOR+HUD_RENDER）；0321=五钩
            // （+SESSION_PING=L-38 模块，姊妹案卷窗口=0321 单版）；
            // [L-48c] +GUI_SCREEN+GUI_ACTION 双钩（0316 updateScreen 字母=d_ 实锤；
            // [L-53] 0325 补钉=c/e 与 0321 逐字同形 javap 实锤 public final e_/protected
            // final a(c.r)，旧"jar 不在本地/码形未验"前提推翻；session-ping 仍不钉=d 无租约腿）
            int hooks = id.equals("inf-20100321") ? 5 : 4;
            hooks += 2;
            eq(id + " GUI_SCREEN", "net/minecraft/client/c/e|"
                    + (id.equals("inf-20100316") ? "d_" : "e_") + "|()V|17|1|ENTRY",
                    t.hookSpecs.get("GUI_SCREEN"));
            eq(id + " GUI_ACTION", "net/minecraft/client/c/e|a|"
                    + "(Lnet/minecraft/client/c/r;)V|20|1|REPLACE",
                    t.hookSpecs.get("GUI_ACTION"));
            // [§52 修复批四·0316 苦力怕腿] 双钩：World.a()V tick ENTRY（起爆收件箱排空
            // 点=原生列循环外）+ EntityCreeper.attackEntity EXIT（引信死件收账）。
            if (id.equals("inf-20100316")) {
                hooks += 2;
                eq(id + " ERA_WORLD_TICK", "net/minecraft/a/a/e|a|()V|17|1|ENTRY",
                        t.hookSpecs.get("ERA_WORLD_TICK"));
                eq(id + " ERA_CREEPER_BOOM", "net/minecraft/a/c/a/d|a|"
                        + "(Lnet/minecraft/a/c/b;F)V|20|1|EXIT",
                        t.hookSpecs.get("ERA_CREEPER_BOOM"));
                eq(id + " creeperFuseF", "Q", t.creeperFuseF);
                eq(id + " creeperTsiF", "O", t.creeperTsiF);
            }
            // [L-57 容器接入批] 四版 +CHEST_ACTIVATE+FURNACE_ACTIVATE（REPLACE 泛化，账本 §57）。
            // 0316 World=a.a.e 容器包 a.a.b.a；0320/0321 World=a.a.f 同包；0325 World=a.a.g
            // 容器包 a.a.c.a（BlockChest a.a.c.a·BlockFurnace a.a.c.s）。
            hooks += 2;
            String cw = id.equals("inf-20100316") ? "a/a/e"
                    : id.equals("inf-20100325") ? "a/a/g" : "a/a/f";
            String cpkg = id.equals("inf-20100325") ? "a/a/c" : "a/a/b";
            eq(id + " CHEST_ACTIVATE", "net/minecraft/" + cpkg + "/a|a|(Lnet/minecraft/"
                    + cw + ";IIILnet/minecraft/a/c/e/a;)Z|17|1|REPLACE",
                    t.hookSpecs.get("CHEST_ACTIVATE"));
            eq(id + " FURNACE_ACTIVATE", "net/minecraft/" + cpkg + "/s|a|(Lnet/minecraft/"
                    + cw + ";IIILnet/minecraft/a/c/e/a;)Z|17|1|REPLACE",
                    t.hookSpecs.get("FURNACE_ACTIVATE"));
            eq(id + " iinventoryClassG", "net.minecraft.a.b", t.iinventoryClassG);
            eq(id + " invLargeChestClassG", "net.minecraft.a.a", t.invLargeChestClassG);
            eq(id + " idChest", Integer.valueOf(54), t.idChest);
            // 0316 无箱类=Proxy 路（chestClassG null）；0320/0321/0325 真箱类俱在。
            // 仅 0325 基类带 d()+World.b() 驱动=nativeSmelt。
            String chestCls = id.equals("inf-20100316") ? null
                    : id.equals("inf-20100325") ? "net.minecraft.a.a.c.a.c"
                    : "net.minecraft.a.a.b.a.c";
            eq(id + " chestClassG", chestCls, t.chestClassG);
            eq(id + " nativeSmelt", id.equals("inf-20100325") ? Boolean.TRUE : null,
                    t.nativeSmelt);
            if (chestCls != null) {
                eq(id + " chestStacksF", id.equals("inf-20100325") ? "e" : "a",
                        t.chestStacksF);
            }
            // [L-58 放置接入批] 四版 +ITEM_PLACE（账本 §58）：a.b.d onItemUse 四版同形
            // public final 17，desc World 字母随件（cw 复用）；0325 Block 迁包 a.a.c.x、
            // ibBlockIDF/onPlaced/stepSound 三字母漂移（au/g/ay），余三版 0313 形。
            hooks += 1;
            // [GateFix 批（账本 §117④⑤）] 0316/0320=24 件名单（+WORLD_GATE_BYPASS
            // +mcWorldF=d）；0321 剔除=setLevel 体零闸串（闸=会话心跳 L-38 域非
            // theWorld 域），0325 不在表范围=双负断言。
            boolean gate = id.equals("inf-20100316") || id.equals("inf-20100320");
            hooks += gate ? 1 : 0;
            eq(id + " ITEM_PLACE", "net/minecraft/a/b/d|a|(Lnet/minecraft/a/b/k;Lnet/minecraft/"
                    + cw + ";IIII)Z|17|1|REPLACE", t.hookSpecs.get("ITEM_PLACE"));
            eq(id + " WORLD_GATE_BYPASS", gate ? "net/minecraft/client/d|a|" + wc
                    + "|17|1|PREFIX_INSTALL" : null, t.hookSpecs.get("WORLD_GATE_BYPASS"));
            eq(id + " mcWorldF", gate ? "d" : null, t.mcWorldF);
            boolean d25 = id.equals("inf-20100325");
            eq(id + " blockClassG", d25 ? "net.minecraft.a.a.c.x" : "net.minecraft.a.a.b.x",
                    t.blockClassG);
            eq(id + " ibBlockIDF", d25 ? "au" : "at", t.ibBlockIDF);
            eq(id + " blockOnPlacedM", d25 ? "g" : "e", t.blockOnPlacedM);
            eq(id + " blockStepSoundF", d25 ? "ay" : "aw", t.blockStepSoundF);
            eq(id + " canplace/collbox/getstep/pitch", "a/a/b/b",
                    t.blockCanPlaceM + "/" + t.blockCollisionBoxM + "/"
                    + t.ssGetStepM + "/" + t.ssPitchF);
            eq(id + " worldSetBlockMetaM", id.equals("inf-20100316") ? "b" : "c",
                    t.worldSetBlockMetaM);
            eq(id + " setBlockM", id.equals("inf-20100316") ? "b" : "c", t.setBlockM);
            eq(id + " getBlockM", "a", t.getBlockM);
            // [L-61 档二] playsound 四版统一形 a(DDD,String,F,F)V（javap -s 全类唯一）；
            // clear 面 itemEntityG 转正（EntityItem=a.c.c.b 四版恒定，ctor (W,DDD,IS)V 唯一命中）
            eq(id + " playSoundM", "a", t.playSoundM);
            eq(id + " itemEntityG", "net.minecraft.a.c.c.b", t.itemEntityG);
            eq(id + " worldGetEntitiesM", "a", t.worldGetEntitiesM);
            eq(id + " placeTargetIds", "8,9,10,11,51", t.placeTargetIds);
            eq(id + " hookSpecs size", Integer.valueOf(hooks),
                    Integer.valueOf(t.hookSpecs.size()));
            if (id.equals("inf-20100321")) {
                eq(id + " SESSION_PING",
                        "net/minecraft/client/d|b|(Lnet/minecraft/client/d;)V|4104|1|ENTRY",
                        t.hookSpecs.get("SESSION_PING"));
                eq(id + " sessionLeaseF", "E", t.sessionLeaseF);
                eq(id + " sessionTicksF", "K", t.sessionTicksF);
            } else {
                eq(id + " sessionLeaseF null", null, t.sessionLeaseF);
            }
            eq(id + " RUN_TICK", "net/minecraft/client/d|" + r[5] + "|()V|2|1|ENTRY",
                    t.hookSpecs.get("RUN_TICK"));
            eq(id + " LOAD_WORLD", "net/minecraft/client/d|a|" + wc + "|17|1|ENTRY",
                    t.hookSpecs.get("LOAD_WORLD"));
            eq(id + " GIANT_CTOR", "net/minecraft/a/c/a/a|<init>|" + wc + "|1|0|NEW_CTOR|net/minecraft/a/c/a/e",
                    t.hookSpecs.get("GIANT_CTOR"));
            // [L-44] HUD 全链 era 字母（四件同形，逐件实 jar javap -c：门读 d:Z@
            // c.l a(F)V@1035；0321 settings 类字母=q 但字段 w 同形（表只钉字段）；
            // 原版无坐标面=null=绘制 0327 形制，字母漂移须显式钉勿抄 0327 m/u）
            eq(id + " hud chain", "f/n/w/d", t.hudPlayerF + "/" + t.hudFontF + "/"
                    + t.hudSettingsF + "/" + t.hudDebugGateF);
            ok(t.hudXyzPaint == null, id + " hudXyzPaint null=draw");
            eq(id + " HUD_RENDER", "net/minecraft/client/c/l|a|(F)V|17|1|EXIT",
                    t.hookSpecs.get("HUD_RENDER"));
            // mobs 10 键（8 叶 + mob 兼容 + monster 正名 a.c.a.e 隐形保真）
            eq(id + " mobs size", Integer.valueOf(10), Integer.valueOf(t.mobClasses.size()));
            eq(id + " monster", "net.minecraft.a.c.a.e", t.mobClasses.get("monster"));
            eq(id + " mob compat", "net.minecraft.a.c.c", t.mobClasses.get("mob"));
            eq(id + " giant", "net.minecraft.a.c.a.a", t.mobClasses.get("giant"));
            eq(id + " tnt", "net.minecraft.a.c.c.a", t.mobClasses.get("tnt"));
            eq(id + " pig", "net.minecraft.a.c.b.c", t.mobClasses.get("pig"));
            eq(id + " sheep", "net.minecraft.a.c.b.b", t.mobClasses.get("sheep"));
            eq(id + " creeper", "net.minecraft.a.c.a.d", t.mobClasses.get("creeper"));
            eq(id + " skeleton", "net.minecraft.a.c.a.c", t.mobClasses.get("skeleton"));
            eq(id + " zombie", "net.minecraft.a.c.a.f", t.mobClasses.get("zombie"));
            eq(id + " spider", "net.minecraft.a.c.a.b", t.mobClasses.get("spider"));
        }
        // 织入面：激活 0316 → client/d 命中 RUN_TICK+LOAD_WORLD、Giant 类 NEW_CTOR
        // 七元组 superOwner、alpha 组零钩隔离
        HookTargets.activate("inf-20100316");
        HookTargets.Target[] mc = HookTargets.forClass("net/minecraft/client/d");
        int mcHooks = 0;
        for (int i = 0; i < mc.length; i++) {
            if ("f".equals(mc[i].methodName) || "a".equals(mc[i].methodName)) {
                mcHooks++;
            }
        }
        ok(mcHooks >= 2, "0316 client/d RUN_TICK+LOAD_WORLD hooked");
        HookTargets.Target[] gc = HookTargets.forClass("net/minecraft/a/c/a/a");
        ok(gc.length == 1 && gc[0].injectMode == HookTargets.NEW_CTOR
                && "net/minecraft/a/c/a/e".equals(gc[0].superOwner),
                "0316 GIANT_CTOR parsed superOwner=a.c.a.e");
        ok(HookTargets.forClass("cn").length == 0, "alpha cn zero-hook");
        // [L-44] HUD 织入腿：c/l 单目标 EXIT 对榫+0327 组 c/m 隔离零
        HookTargets.Target[] hud16 = HookTargets.forClass("net/minecraft/client/c/l");
        ok(hud16.length == 1 && HookTargets.HUD_RENDER.equals(hud16[0].hookId)
                && "a".equals(hud16[0].methodName) && "(F)V".equals(hud16[0].desc)
                && hud16[0].access == 0x0011 && hud16[0].injectMode == HookTargets.EXIT,
                "0316 c/l HUD_RENDER EXIT woven");
        ok(HookTargets.forClass("net/minecraft/client/c/m").length == 0, "0316 no 0327 c/m leak");
        // 0321 漂移腿：RUN_TICK=g()V（f 被新 e()V 挤位，勿抄邻版）
        HookTargets.activate("inf-20100321");
        HookTargets.Target[] mc21 = HookTargets.forClass("net/minecraft/client/d");
        boolean gHook = false;
        for (int i = 0; i < mc21.length; i++) {
            if ("g".equals(mc21[i].methodName)) {
                gHook = true;
            }
        }
        ok(gHook, "0321 RUN_TICK=g()V hooked");
        // [L-38] Session Conflict 屏蔽模块端到端：假 client.d（0321 三钩形制，
        // b(d)V flags=0x1008 STATIC|SYNTHETIC 实 jar 形制）过真 Transformers 织入
        // →define→b(mc)→static E 应=实例 K（本地续租）。strict-match 不破=织入
        // null 返回，本腿响亮失败。
        VersionRegistry.activate("inf-20100321");
        byte[] fake = makeFakeClientD();
        byte[] woven = new Transformers().transform(null, "net/minecraft/client/d",
                null, null, fake);
        ok(woven != null, "0321 fake client.d woven (SESSION_PING strict-match)");
        FakeLoader fl = new FakeLoader(A2TableInfdevEntityTest.class.getClassLoader());
        fl.def("net.minecraft.a.a.f", makeFakeEmpty("net/minecraft/a/a/f"));
        Class<?> fc = fl.def("net.minecraft.client.d", woven);
        Object mcInst = fc.newInstance();
        java.lang.reflect.Field kf = fc.getDeclaredField("K");
        kf.setAccessible(Boolean.TRUE);
        kf.setInt(mcInst, 777);
        java.lang.reflect.Method bm = fc.getDeclaredMethod("b", fc);
        bm.setAccessible(Boolean.TRUE); // 包私有 static（0x1008 无 PUBLIC 位）
        bm.invoke(null, mcInst);
        java.lang.reflect.Field ef = fc.getDeclaredField("E");
        ef.setAccessible(Boolean.TRUE);
        eq("0321 lease E=ticksRan K", Long.valueOf(777), ef.get(null));
        // 基线不回退：0327=L-65 JSON 数据化件 + kind 正名批 monster 入册（a.c.a.e 隐形保真）
        VersionTable t327 = VersionRegistry.byVersionId("inf-20100327");
        ok(t327 != null, "0327 JSON present");
        eq("0327 setBlockM", "c", t327.setBlockM);
        eq("0327 monster", "net.minecraft.a.c.a.e", t327.mobClasses.get("monster"));
        eq("0327 mob compat", "net.minecraft.a.c.c", t327.mobClasses.get("mob"));
        // [L-42] y≤126 写闸行为腿（0316 光照冻结雷，姊妹案 §0/§3）：闸先于 require
        // =安全否决优先；y=126 过闸后到 require（0316 setBlockM null=UNSUPPORTED，
        // 闸不误伤不连坐）。WorldOps 静态 T 本 JVM 首触绑 0316（此前各腿零触 WorldOps）。
        VersionRegistry.activate("inf-20100316");
        try {
            WorldOps.setBlock(null, 0, 127, 0, 1);
            ok(false, "0316 y=127 must REJECTED by gate");
        } catch (WorldOps.Rejected gate) {
            ok(gate.getMessage().indexOf("lighting-freeze") >= 0, "0316 y=127 gate REJECTED");
        } catch (Throwable other) {
            ok(false, "0316 y=127 wrong throwable: " + other);
        }
        // [L-43 翻面] 0316 setBlockM=b 已钉=y=126 过闸直抵 invoke（无头无 resolve
        // =NPE 触达证明；若得 Rejected=闸误伤 FAIL）
        try {
            WorldOps.setBlock(null, 0, 126, 0, 1);
            ok(false, "0316 y=126 must not silently pass");
        } catch (WorldOps.Rejected gate) {
            ok(false, "0316 y=126 must pass gate: " + gate.getMessage());
        } catch (Throwable reach) {
            ok(true, "0316 y=126 passes gate reaches invoke");
        }
        System.out.println("A2TableInfdevEntityTest PASS (" + checks + " checks)");
    }

    /** 假 client.d：0321 织入面所需四成员（<init>/g()V@2/a(a.a.f)V@17/b(d)V@0x1008）
     *  + E:J static + K:I 实例。body 全空，注入体是唯一行为来源。 */
    static byte[] makeFakeClientD() {
        org.objectweb.asm.ClassWriter cw = new org.objectweb.asm.ClassWriter(0);
        cw.visit(org.objectweb.asm.Opcodes.V1_6, org.objectweb.asm.Opcodes.ACC_PUBLIC,
                "net/minecraft/client/d", null, "java/lang/Object", null);
        cw.visitField(org.objectweb.asm.Opcodes.ACC_PRIVATE | org.objectweb.asm.Opcodes.ACC_STATIC,
                "E", "J", null, null).visitEnd();
        cw.visitField(org.objectweb.asm.Opcodes.ACC_PRIVATE, "K", "I", null, null).visitEnd();
        org.objectweb.asm.MethodVisitor mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC,
                "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL, "java/lang/Object",
                "<init>", "()V", false);
        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();
        mv = cw.visitMethod(0x0002, "g", "()V", null, null);
        mv.visitCode();
        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
        mv.visitMaxs(1, 0);
        mv.visitEnd();
        mv = cw.visitMethod(0x0011, "a", "(Lnet/minecraft/a/a/f;)V", null, null);
        mv.visitCode();
        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
        mv.visitMaxs(1, 2);
        mv.visitEnd();
        mv = cw.visitMethod(0x1008, "b", "(Lnet/minecraft/client/d;)V", null, null);
        mv.visitCode();
        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();
        cw.visitEnd();
        return cw.toByteArray();
    }

    /** 空假类（World 占位=解 a(a.a.f)V 描述符类加载）。 */
    static byte[] makeFakeEmpty(String internalName) {
        org.objectweb.asm.ClassWriter cw = new org.objectweb.asm.ClassWriter(0);
        cw.visit(org.objectweb.asm.Opcodes.V1_6, org.objectweb.asm.Opcodes.ACC_PUBLIC,
                internalName, null, "java/lang/Object", null);
        cw.visitEnd();
        return cw.toByteArray();
    }

    static final class FakeLoader extends ClassLoader {
        FakeLoader(ClassLoader parent) {
            super(parent);
        }
        Class<?> def(String binaryName, byte[] b) {
            return defineClass(binaryName, b, 0, b.length);
        }
    }
}
