// [L-35 画像批 2026-11-30 / L-40 活体定谳 2026-11-30] inf-20100227/0313 两件部分画像对榫
// （B5 数据路线=registry/fingerprints/*.json mca-runtime-v1，两件已 draft→live；
// 取证=sig/code-20100227/0313 转储+实 jar javap 逐槽复核，假绿纪律零抄邻版；
// §25 三重死负判决：spawn/dead/entityList/save 全缺键=UNSUPPORTED 响亮；
// L-40 活体：双钩 HOOKED+WORLD_CREATED 字母实锤（0227=a.a.e/0313=a.a.f）
// +gp/tp/look 正腿+负腿五连响亮（含 L-39 补闸 getblock/getmeta 复验）；
// L-43 0313 方块面转正 a/b/d——jar -c 实锤 b(IIII)Z 自通知（§20 六参 notify
// 案翻正：a(IIIIII)V=纯广播不写块）；
// [L-61 档一] 0227 方块面转正 a/a——实 jar javap -c 双唯一形实锤：
// a(III)I=getfield k(La/a/f;)→invokevirtual f.a(III)I 纯委托 CPG=getBlockId；
// a(IIII)Z=k.a(IIII)Z 写成功后 j:List 观察者循环 a.a.b.a(III)V=setBlockWithNotify
// （§12 候选→§13 CPG 诱饵翻案→§35 挂账→本批 -c 定谳）。getMetaM 维持 null=
// 0227 chunk 仅 blocks 单数组无 data 半字节面=结构性无 meta 非欠账）
package com.mcworldagent.agent;

/**
 * 0227/0313 两件对榫：
 * 1. 注册三态（BY_ID/BY_SHA1+activate，sha=在库 jar 实算对榫）；
 * 2. ops entity 面钉值（两件同形：Entity=a.c.b pos g/h/i mot j/k/l yaw m/n
 *    setPosRot=b(DDDFF)V healthF=W entityTypeM=o 死桩 playerF=b）；
 * 3. 负腿响亮（spawnEntityM/setEntityDeadM/entityListM/saveWorldM/worldTimeF/
 *    spawnXF 全 null=§25 三重死+§20 结构断代；[L-61] 0227 get/setBlock 面转正
 *    a/a 后仅 getMeta 维持结构性响亮）；
 * 4. hooks 双钩（RUN_TICK=client/d f()V access2 run@1397/1411 调用位实锤；
 *    LOAD_WORLD=client/d a(World)V access 0x11，World 字母断代 e→f）；
 * 5. mobs 10 键（8 叶+kind，串锚 bow/fuse/sheep/pig/smoke+spider a()Entity 定名；
 *    [L-48k] 翻案：叶构造器复缺=NEW_CTOR 复活面挂七钩（GIANT+六叶，判决③），
 *    spawn 值腿仍 §25 三重死（spawnEntityM null）待工程二接通）；
 * 6. 跨组隔离+基线不回退（0327=L-65 JSON 数据化路）。
 */
public class A2TableInfdevProtoTest {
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

    /** 补闸判据：Runnable 内 UnsupportedOp→IllegalStateException("loud") 标记=PASS；
     *  NPE/其他=FAIL（0227 活体原案=getblock NPE）。 */
    static void gateLoud(String name, Runnable r) {
        checks++;
        try {
            r.run();
            ok(false, name + " should throw");
        } catch (IllegalStateException loud) {
            ok("loud".equals(loud.getMessage()), name + " UNSUPPORTED loud");
        } catch (Throwable t) {
            ok(false, name + " wrong throwable: " + t);
        }
    }

    /** {id, sha, World 字母, LOAD desc World 字母}。 */
    static final String[][] TWO = {
        {"inf-20100227", "78ba00379a9c55e692a55c9b9464a2c7f46281a9", "e", "e"},
        {"inf-20100313", "65a00a10001978538ab8eef1a2533f47d4ecbe23", "f", "f"},
    };

    public static void main(String[] args) {
        for (int i = 0; i < TWO.length; i++) {
            String[] r = TWO[i];
            String id = r[0];
            VersionTable t = VersionRegistry.byVersionId(id);
            ok(t != null, id + " BY_ID");
            eq(id + " sha", r[1], t.jarSha1);
            eq(id + " family", "G2", t.family);
            ok(VersionRegistry.byJarSha1(r[1]) == t, id + " BY_SHA1 same-object");
            ok(VersionRegistry.activate(id), id + " activate");
            eq(id + " current", id, VersionRegistry.currentVersionId());
            // ops entity 面（两件同形，逐件 javap 实锤）
            eq(id + " entityClassG", "net.minecraft.a.c.b", t.entityClassG);
            eq(id + " entityTypeM", "o", t.entityTypeM);
            eq(id + " healthF", "W", t.healthF);
            eq(id + " playerF", "b", t.playerF);
            eq(id + " posX", "g", t.posXF);
            eq(id + " posY", "h", t.posYF);
            eq(id + " posZ", "i", t.posZF);
            eq(id + " motX", "j", t.motXF);
            eq(id + " motY", "k", t.motYF);
            eq(id + " motZ", "l", t.motZF);
            eq(id + " yaw", "m", t.yawF);
            eq(id + " pitch", "n", t.pitchF);
            eq(id + " setPosRotM", "b", t.setPosRotM);
            eq(id + " setPosRotDesc", "(DDDFF)V", t.setPosRotDesc);
            // 负腿响亮（§25 三重死+§20 结构断代：缺键=null=UNSUPPORTED）
            ok(t.spawnEntityM == null, id + " spawnEntityM null");
            ok(t.setEntityDeadM == null, id + " setEntityDeadM null");
            ok(t.entityListM == null, id + " entityListM null");
            ok(t.entityListClassG == null, id + " entityListClassG null");
            ok(t.saveWorldM == null, id + " saveWorldM null");
            // [L-46] saveexport 面转正（§39 钉表）：worldTimeF=0227 c/0313 j（private int，
            // resolve 改声明链解析）；spawnXF=f 两件同形（float）——旧 null 负腿退役
            eq(id + " worldTimeF", "inf-20100227".equals(id) ? "c" : "j", t.worldTimeF);
            eq(id + " spawnXF", "f", t.spawnXF);
            eq(id + " providerF", "inf-20100227".equals(id) ? "k" : "q", t.providerF);
            eq(id + " chunkBlocksF", "a", t.chunkBlocksF);
            if ("inf-20100313".equals(id)) {
                // [L-43] 方块面转正（0313 实 jar javap -c 双证=b(IIII)Z 自通知：
                // chunk.setBlockID 写+p 观察者循环 a/a.b.a(III)V+布尔返回；
                // §20 六腿表"六参 a(IIIIII)V notify setter/0316 静默"系树名误读，
                // 该案体=纯广播不写块，本案卷翻正）
                eq(id + " getBlockM", "a", t.getBlockM);
                eq(id + " setBlockM", "b", t.setBlockM);
                eq(id + " getMetaM", "d", t.getMetaM);
            } else {
                // [L-61 档一] 0227 方块面转正 a/a（javap -c 双唯一形实锤，文件头注）；
                // getMetaM 维持 null=无 data 数组（结构性，非欠账）。
                eq(id + " getBlockM", "a", t.getBlockM);
                eq(id + " setBlockM", "a", t.setBlockM);
                ok(t.getMetaM == null, id + " getMetaM null（0227 无 data 数组）");
            }
            // [L-61 档二] playsound 六件统一形 a(DDD,String,F,F)V（javap -s 全类唯一）；
            // itemEntityG 两件本已钉（drop 面消费），随本批显式对榫。
            eq(id + " playSoundM", "a", t.playSoundM);
            eq(id + " itemEntityG", "net.minecraft.a.c.c.b", t.itemEntityG);
            // [E2/E1] era 实体+容器面（账本 §52，两版成员字母全同、类字母 World/
            // EntityMap/EntityMapSlot 断代）：EntityMap 网格镜像注入=渲染零注入。
            eq(id + " entityMapClassG", "inf-20100227".equals(id)
                    ? "net.minecraft.a.a.h" : "net.minecraft.a.a.g", t.entityMapClassG);
            eq(id + " worldEntityMapF", "a", t.worldEntityMapF);
            eq(id + " em grid", "a/b/c/d", t.emWidthF + "/" + t.emDepthF
                    + "/" + t.emHeightF + "/" + t.emGridF);
            eq(id + " entityOnUpdateM", "a_", t.entityOnUpdateM);
            eq(id + " entityIsDeadF", "t", t.entityIsDeadF);
            eq(id + " entitySetSizeM", "a", t.entitySetSizeM);
            eq(id + " entitySetPosM", "a", t.entitySetPosM);
            eq(id + " entityLastTickF", "A/B/C", t.entityLastTickXF + "/"
                    + t.entityLastTickYF + "/" + t.entityLastTickZF);
            eq(id + " entityBoxF", "q", t.entityBoxF);
            eq(id + " livingTextureF", "V", t.livingTextureF);
            eq(id + " teBlockIdM", "a", t.teBlockIdM);
            eq(id + " iinventoryClassG", "net.minecraft.a.b", t.iinventoryClassG);
            eq(id + " tileEntityFurnaceClassG", "net.minecraft.a.a.b.a.b",
                    t.tileEntityFurnaceClassG);
            eq(id + " furnace faces", "a/b/c/d", t.furnaceStacksF + "/" + t.teBurnF
                    + "/" + t.furnaceBurnTotalF + "/" + t.teCookF);
            eq(id + " idChest", Integer.valueOf(54), t.idChest);
            eq(id + " idFurnace", Integer.valueOf(61) + "/" + Integer.valueOf(62),
                    t.idFurnace1 + "/" + t.idFurnace2);
            // [L-42] 冻结写闸表面对榫（案卷窗=0313~0316）：0313 钉 126、
            // 0227 无光照系统=无冻结链不钉（null=不闸）
            eq(id + " writeYMax", "inf-20100313".equals(id)
                    ? Integer.valueOf(126) : null, t.writeYMax);
            // [getinfo 种子源批] difficultyF 转正（§53 树+字节码双实锤：Minecraft
            // `theWorld.difficultySetting=options.difficulty` 唯一 World int 写腿
            // javap -c 1045:putfield；两件全 public int c；消费面=EntityMob 抹杀/
            // EntityPlayer 和平回血）。noiseSeedLeg=true=真种子源=Perlin 构造流。
            eq(id + " difficultyF", "c", t.difficultyF);
            eq(id + " noiseSeedLeg", Boolean.TRUE, t.noiseSeedLeg);
            // [L-44] HUD 全链 era 字母（六件同形，逐件实 jar javap -c 实锤：
            // GuiIngame=c.l a(F)V 0x0011 单参 ctor；门读 d:Z@a(F)V@1035；
            // f=thePlayer(client.g.a)/n=fontRenderer(client.c.j)/w=settings(client.p，
            // 0321 类=q)——GuiIngame 体 getfield 读点锚定；原版无坐标面=null=绘制
            // （0327 形制）。⚠️ 与 0327/0624 默认 f/m/u/d 字母漂移，必须显式钉）
            eq(id + " hud chain", "f/n/w/d", t.hudPlayerF + "/" + t.hudFontF + "/"
                    + t.hudSettingsF + "/" + t.hudDebugGateF);
            ok(t.hudXyzPaint == null, id + " hudXyzPaint null=draw");
            // hooks 三钩（RUN_TICK+LOAD_WORLD+HUD_RENDER；无 SAVE=判决缺位，§25/§27 同型）
            // [L-48c] +GUI_SCREEN+GUI_ACTION（0227 c.e 形制实锤 jar 在盘）
            // [L-48k] +七 CTOR（GIANT_CTOR+六叶 NEW_CTOR 补钉，判决③随本批；
            // desc=该件 World 字母，superOwner pig/sheep→Animal a.c.b.a、
            // 余五→Monster a.c.a.e；0316 同配方先例 inf-20100316.json L64）
            // [E1] +CHEST_ACTIVATE/FURNACE_ACTIVATE（REPLACE 泛化，账本 §52）
            // [§52 修复批] +ERA_WORLD_TICK（era tick 挪进 World.d()V=暂停门控自带）
            // [§52 修复批三腿] +RENDER_ENTITIES（renderEntities 死桩 REPLACE）
            // [§52 放置腿] +ITEM_PLACE（onItemUse 原体复刻；[L-62c 二翻] 占用门=0415
            // checkIfAABBIsClear1 形：Living/TNT 挡、物品箭放行，账本 §62 补记二）
            // [§52 修复批三·掉落腿] +BLOCK_DROP（dropBlockAsItem 孤儿件 REPLACE 入双轨）
            // [§52 修复批三·拾取腿] +ERA_ITEM_PICKUP（EntityItem.a_ EXIT 盒碰撞入包）
            // [§52 修复批三·Q 丢弃腿] +PLAYER_DROP（dropPlayerItemWithRandomChoice 孤儿件 REPLACE）
            // [GateFix 批（账本 §117④⑤）] +WORLD_GATE_BYPASS=22 钩+mcWorldF=d
            eq(id + " hookSpecs size", Integer.valueOf(22), Integer.valueOf(t.hookSpecs.size()));
            eq(id + " WORLD_GATE_BYPASS", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/"
                    + r[3] + ";)V|17|1|PREFIX_INSTALL", t.hookSpecs.get("WORLD_GATE_BYPASS"));
            eq(id + " mcWorldF", "d", t.mcWorldF);
            String ctorTail = "|<init>|(Lnet/minecraft/a/a/" + r[3]
                    + ";)V|1|0|NEW_CTOR|";
            eq(id + " GIANT_CTOR", "net/minecraft/a/c/a/a" + ctorTail + "net/minecraft/a/c/a/e",
                    t.hookSpecs.get("GIANT_CTOR"));
            eq(id + " PIG_CTOR", "net/minecraft/a/c/b/c" + ctorTail + "net/minecraft/a/c/b/a",
                    t.hookSpecs.get("PIG_CTOR"));
            eq(id + " SHEEP_CTOR", "net/minecraft/a/c/b/b" + ctorTail + "net/minecraft/a/c/b/a",
                    t.hookSpecs.get("SHEEP_CTOR"));
            eq(id + " SPIDER_CTOR", "net/minecraft/a/c/a/b" + ctorTail + "net/minecraft/a/c/a/e",
                    t.hookSpecs.get("SPIDER_CTOR"));
            eq(id + " SKELETON_CTOR", "net/minecraft/a/c/a/c" + ctorTail + "net/minecraft/a/c/a/e",
                    t.hookSpecs.get("SKELETON_CTOR"));
            eq(id + " CREEPER_CTOR", "net/minecraft/a/c/a/d" + ctorTail + "net/minecraft/a/c/a/e",
                    t.hookSpecs.get("CREEPER_CTOR"));
            eq(id + " ZOMBIE_CTOR", "net/minecraft/a/c/a/f" + ctorTail + "net/minecraft/a/c/a/e",
                    t.hookSpecs.get("ZOMBIE_CTOR"));
            // [L-48k] 手置面槽（Entity.width/height 字母六件恒 v/w，本批 javap 全核）
            eq(id + " widthF", "v", t.widthF);
            eq(id + " heightF", "w", t.heightF);
            eq(id + " GUI_SCREEN", "net/minecraft/client/c/e|e_|()V|17|1|ENTRY",
                    t.hookSpecs.get("GUI_SCREEN"));
            eq(id + " GUI_ACTION", "net/minecraft/client/c/e|a|"
                    + "(Lnet/minecraft/client/c/r;)V|20|1|REPLACE",
                    t.hookSpecs.get("GUI_ACTION"));
            // [E1] 容器 GUI 腿 REPLACE 钩（账本 §52）：blockActivated(World,III,
            // EntityPlayer)Z public final 17，desc World 字母随件断代（r[3]）。
            eq(id + " CHEST_ACTIVATE", "net/minecraft/a/a/b/a|a|(Lnet/minecraft/a/a/"
                    + r[3] + ";IIILnet/minecraft/a/c/e/a;)Z|17|1|REPLACE",
                    t.hookSpecs.get("CHEST_ACTIVATE"));
            eq(id + " FURNACE_ACTIVATE", "net/minecraft/a/a/b/s|a|(Lnet/minecraft/a/a/"
                    + r[3] + ";IIILnet/minecraft/a/c/e/a;)Z|17|1|REPLACE",
                    t.hookSpecs.get("FURNACE_ACTIVATE"));
            // [§52 放置腿] ItemBlock=a.b/d 两版同形；desc World 字母随件断代（r[3]）
            eq(id + " ITEM_PLACE", "net/minecraft/a/b/d|a|(Lnet/minecraft/a/b/k;Lnet/minecraft/a/a/"
                    + r[3] + ";IIII)Z|17|1|REPLACE",
                    t.hookSpecs.get("ITEM_PLACE"));
            // [§52 修复批] era tick 钩=World.d()V ENTRY（public final 17；暂停门控
            // 由原版调用点自带，MCAHooks.onEraWorldTick 承接 this World）。
            eq(id + " ERA_WORLD_TICK", "net/minecraft/a/a/" + r[3] + "|d|()V|17|1|ENTRY",
                    t.hookSpecs.get("ERA_WORLD_TICK"));
            // [§52 修复批三腿] renderEntities REPLACE（两版同形：client/a/b）
            eq(id + " RENDER_ENTITIES", "net/minecraft/client/a/b|a|(Lnet/minecraft/a/d/a;"
                    + "Lnet/minecraft/client/a/b/c;F)V|17|1|REPLACE",
                    t.hookSpecs.get("RENDER_ENTITIES"));
            // [§52 修复批四·箭孤儿腿] EntityArrow(World,EntityLiving) ctor EXIT
            // （两版同字母 a.c.d/a，desc World 字母随件断代 r[3]）
            eq(id + " ERA_ARROW_ADD", "net/minecraft/a/c/d/a|<init>|(Lnet/minecraft/a/a/"
                    + r[3] + ";Lnet/minecraft/a/c/e;)V|1|1|EXIT",
                    t.hookSpecs.get("ERA_ARROW_ADD"));
            eq(id + " renderManagerClassG", "net.minecraft.client.a.a.i", t.renderManagerClassG);
            eq(id + " rmInstanceF", "a", t.rmInstanceF);
            eq(id + " rmRenderM", "a", t.rmRenderM);
            eq(id + " rmCamM", "a", t.rmCamM);
            eq(id + " rgEngineF", "c", t.rgEngineF);
            eq(id + " rgWorldF", "b", t.rgWorldF);
            // [§52 player 腿] RG.mc 两版异字母（0227=m/0313=k，逐件 javap 实锤），
            // options=w、thirdPersonView=v 同形（字节 getfield v:Z 锚）
            eq(id + " rgMcF", "inf-20100227".equals(id) ? "m" : "k", t.rgMcF);
            eq(id + " mcOptionsF", "w", t.mcOptionsF);
            eq(id + " optsThirdPersonF", "v", t.optsThirdPersonF);
            // [§52 视锥腿] Vec3D a/b/c + Frustrum.a(AABB)Z 两件同形（javap 逐件核）
            eq(id + " vec chain", "a/b/c", t.vecXCF + "/" + t.vecYCF + "/" + t.vecZCF);
            eq(id + " frustumBoxM", "a", t.frustumBoxM);
            eq(id + " rgTotalF", "y", t.rgTotalF);
            eq(id + " rgDrawnF", "z", t.rgDrawnF);
            // [§52 0227 活测修] -cam 外套世代门：0313 视图矩阵只含旋转+±0.1=包(true)；
            // 0227 EntityRenderer L369 已含 -cam 平移=不包(null)（双减甩屏根因）。
            eq(id + " renderCamWrap", "inf-20100313".equals(id) ? Boolean.TRUE : null,
                    t.renderCamWrap);
            eq(id + " HUD_RENDER", "net/minecraft/client/c/l|a|(F)V|17|1|EXIT",
                    t.hookSpecs.get("HUD_RENDER"));
            eq(id + " RUN_TICK", "net/minecraft/client/d|f|()V|2|1|ENTRY",
                    t.hookSpecs.get("RUN_TICK"));
            eq(id + " LOAD_WORLD", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/"
                    + r[3] + ";)V|17|1|ENTRY", t.hookSpecs.get("LOAD_WORLD"));
            // mobs 11 键（8 叶+kind+[E2 箭腿]arrow；字母恒 0316 形，串锚自验）
            eq(id + " mobs size", Integer.valueOf(11), Integer.valueOf(t.mobClasses.size()));
            eq(id + " arrow", "net.minecraft.a.c.d.a", t.mobClasses.get("arrow"));
            eq(id + " itemEntityG", "net.minecraft.a.c.c.b", t.itemEntityG);
            eq(id + " mob", "net.minecraft.a.c.c", t.mobClasses.get("mob"));
            eq(id + " monster", "net.minecraft.a.c.a.e", t.mobClasses.get("monster"));
            eq(id + " creeper", "net.minecraft.a.c.a.d", t.mobClasses.get("creeper"));
            eq(id + " zombie", "net.minecraft.a.c.a.f", t.mobClasses.get("zombie"));
            eq(id + " skeleton", "net.minecraft.a.c.a.c", t.mobClasses.get("skeleton"));
            eq(id + " spider", "net.minecraft.a.c.a.b", t.mobClasses.get("spider"));
            eq(id + " pig", "net.minecraft.a.c.b.c", t.mobClasses.get("pig"));
            eq(id + " sheep", "net.minecraft.a.c.b.b", t.mobClasses.get("sheep"));
            eq(id + " tnt", "net.minecraft.a.c.c.a", t.mobClasses.get("tnt"));
            eq(id + " giant", "net.minecraft.a.c.a.a", t.mobClasses.get("giant"));
        }
        // [L-39 补闸腿→L-61 收窄] 0227 get/setBlock 面转正后两负腿退役
        // （原案=null 直通 invoke NPE 的补闸实证，现槽已钉 a/a=正向腿，活测对账收口）；
        // 仅 getMeta 维持响亮 UnsupportedOp 非 NPE（getMetaM null=无 data 数组）。
        VersionRegistry.activate("inf-20100227");
        gateLoud("getMeta", new Runnable() {
            public void run() {
                try {
                    WorldOps.getMeta(null, 0, 64, 0);
                } catch (WorldOps.UnsupportedOp loud) {
                    throw new IllegalStateException("loud", loud);
                } catch (Exception other) {
                    throw new RuntimeException(other);
                }
            }
        });
        // [L-42→L-61] 原"setBlock y127 no-gate"负腿随方块面转正退役（setBlockM 已钉
        // =不再走 require 响亮；无闸判决由 writeYMax null 钉值断言承载，见主循环）。
        // 跨组隔离：激活 0227 后 client/d 命中、alpha cn 零钩
        HookTargets.activate("inf-20100227");
        ok(HookTargets.forClass("net/minecraft/client/d").length > 0, "0227 client/d hooked");
        ok(HookTargets.forClass("cn").length == 0, "alpha cn zero-hook");
        // [L-44] HUD 织入腿：c/l 单目标 EXIT 全字段对榫+0327 组 c/m 隔离零
        HookTargets.Target[] hud227 = HookTargets.forClass("net/minecraft/client/c/l");
        ok(hud227.length == 1 && HookTargets.HUD_RENDER.equals(hud227[0].hookId)
                && "a".equals(hud227[0].methodName) && "(F)V".equals(hud227[0].desc)
                && hud227[0].access == 0x0011 && hud227[0].injectMode == HookTargets.EXIT,
                "0227 c/l HUD_RENDER EXIT woven");
        ok(HookTargets.forClass("net/minecraft/client/c/m").length == 0, "0227 no 0327 c/m leak");
        HookTargets.activate("inf-20100313");
        ok(HookTargets.forClass("net/minecraft/client/d").length > 0, "0313 client/d hooked");
        ok(HookTargets.forClass("net/minecraft/client/c/l").length == 1, "0313 c/l HUD woven");
        // [L-65] 0327 JSON 数据化（账本 §65）：硬编码 build0327/TARGETS_0327 已退役，
        // 运行时件 inf-20100327.json（mca-runtime-v1）承接——断言群=JSON 路形制。
        VersionTable t327 = VersionRegistry.byVersionId("inf-20100327");
        ok(t327 != null, "0327 JSON present");
        ok(VersionRegistry.byJarSha1("47b1b32430a211520993552ba0a5e00c1af44724") == t327,
                "0327 BY_SHA1 same-object");
        eq("0327 setBlockM", "c", t327.setBlockM);
        // [L-63 放置补链，账本 §63] 0327 放置槽群+ITEM_PLACE 钩（字母=正身 jar
        // javap 调用点实锤，L-65 转写入 JSON 件）。
        eq("0327 place chain", "c/a/c/a/a/g/ay/b/a/b",
                t327.blockBlocksListF + "/" + t327.placeGetBlockIdM + "/"
                        + t327.worldSetBlockMetaM + "/" + t327.blockCanPlaceM + "/"
                        + t327.blockCollisionBoxM + "/" + t327.blockOnPlacedM + "/"
                        + t327.blockStepSoundF + "/" + t327.ssGetStepM + "/"
                        + t327.ssVolumeF + "/" + t327.ssPitchF);
        eq("0327 ibBlockIDF", "au", t327.ibBlockIDF);
        eq("0327 entityClassG", "net.minecraft.a.c.b", t327.entityClassG);
        eq("0327 worldGetEntitiesM", "a", t327.worldGetEntitiesM);
        eq("0327 placeTargetIds", "8,9,10,11,51", t327.placeTargetIds);
        eq("0327 tnt", "net.minecraft.a.c.c.a", t327.mobClasses.get("tnt"));
        // [L-65] JSON 路八钩六元组断言（策略 a：迁移即换轨，硬编码九组快照除名）
        eq("0327 hookSpecs size", Integer.valueOf(8), Integer.valueOf(t327.hookSpecs.size()));
        eq("0327 SAVE_WORLD", "net/minecraft/a/a/f|a|(Z)V|2|1|ENTRY",
                t327.hookSpecs.get("SAVE_WORLD"));
        eq("0327 WORLD_CTOR", "net/minecraft/a/a/f|<init>|"
                + "(Ljava/io/File;Ljava/lang/String;)V|1|1|ENTRY",
                t327.hookSpecs.get("WORLD_CTOR"));
        eq("0327 RUN_TICK", "net/minecraft/client/d|h|()V|2|1|ENTRY",
                t327.hookSpecs.get("RUN_TICK"));
        eq("0327 LOAD_CHUNK", "net/minecraft/a/a/e/c|d|(II)Lnet/minecraft/a/a/e/d;"
                + "|2|1|ENTRY_AND_RESULT", t327.hookSpecs.get("LOAD_CHUNK"));
        eq("0327 GEN_HEIGHT", "net/minecraft/a/a/e/d|a|()V|17|1|ENTRY",
                t327.hookSpecs.get("GEN_HEIGHT"));
        eq("0327 GIANT_CTOR", "net/minecraft/a/c/a/a|<init>|(Lnet/minecraft/a/a/f;)V"
                + "|1|0|NEW_CTOR|net/minecraft/a/c/a/e", t327.hookSpecs.get("GIANT_CTOR"));
        eq("0327 HUD_RENDER", "net/minecraft/client/c/m|a|(F)V|17|1|EXIT",
                t327.hookSpecs.get("HUD_RENDER"));
        eq("0327 ITEM_PLACE", "net/minecraft/a/b/d|a|(Lnet/minecraft/a/b/k;"
                + "Lnet/minecraft/a/a/f;IIII)Z|17|1|REPLACE",
                t327.hookSpecs.get("ITEM_PLACE"));
        HookTargets.activate("inf-20100327");
        HookTargets.Target[] pl327 = HookTargets.forClass("net/minecraft/a/b/d");
        ok(pl327.length == 1 && HookTargets.ITEM_PLACE.equals(pl327[0].hookId)
                && "a".equals(pl327[0].methodName)
                && "(Lnet/minecraft/a/b/k;Lnet/minecraft/a/a/f;IIII)Z".equals(pl327[0].desc)
                && pl327[0].access == 0x0011 && pl327[0].expectedHits == 1
                && pl327[0].injectMode == HookTargets.REPLACE,
                "0327 ITEM_PLACE REPLACE woven");
        // 占用查询路分派断言：0327 钉 worldGetEntitiesM=原生路，EntityMap 面保持 null
        ok(t327.entityMapClassG == null, "0327 no EntityMap grid (native getEntities route)");
        // [L-64 0330 onboarding，账本 §64] JSON 路表（mca-runtime-v1，镜像 0327 硬编码
        // 形制）：锚=retromcp client.tiny 正查×实 jar javap 双路对榫，全槽与 0327 同带
        // 零漂移；姊妹仓无 0330 树（0327→0413 跳空），1203 件=mod 还原件不可作事实依据。
        VersionTable t330 = VersionRegistry.byVersionId("inf-20100330");
        ok(t330 != null, "0330 JSON present");
        ok(VersionRegistry.byJarSha1("a74c8ee1ecd57999e242952697bbde6cc0904f99") == t330,
                "0330 BY_SHA1 same-object");
        ok(VersionRegistry.activate("inf-20100330"), "0330 activate");
        eq("0330 current", "inf-20100330", VersionRegistry.currentVersionId());
        eq("0330 saveWorldM", "a", t330.saveWorldM);
        eq("0330 saveWorldDesc", "(Z)V", t330.saveWorldDesc);
        eq("0330 setBlockM", "c", t330.setBlockM);
        eq("0330 getBlockM", "a", t330.getBlockM);
        eq("0330 playerF", "c", t330.playerF);
        eq("0330 healthF", "W", t330.healthF);
        eq("0330 iframesF", "K", t330.iframesF);
        eq("0330 blockClassG", "net.minecraft.a.a.b.x", t330.blockClassG);
        eq("0330 place chain", "c/a/c/a/a/g/ay/b/a/b",
                t330.blockBlocksListF + "/" + t330.placeGetBlockIdM + "/"
                        + t330.worldSetBlockMetaM + "/" + t330.blockCanPlaceM + "/"
                        + t330.blockCollisionBoxM + "/" + t330.blockOnPlacedM + "/"
                        + t330.blockStepSoundF + "/" + t330.ssGetStepM + "/"
                        + t330.ssVolumeF + "/" + t330.ssPitchF);
        eq("0330 ibBlockIDF", "au", t330.ibBlockIDF);
        eq("0330 worldGetEntitiesM", "a", t330.worldGetEntitiesM);
        ok(t330.entityMapClassG == null, "0330 no EntityMap grid (native getEntities route)");
        eq("0330 hookSpecs size", Integer.valueOf(8), Integer.valueOf(t330.hookSpecs.size()));
        eq("0330 RUN_TICK", "net/minecraft/client/d|h|()V|2|1|ENTRY",
                t330.hookSpecs.get("RUN_TICK"));
        eq("0330 HUD_RENDER", "net/minecraft/client/c/m|a|(F)V|17|1|EXIT",
                t330.hookSpecs.get("HUD_RENDER"));
        eq("0330 SAVE_WORLD", "net/minecraft/a/a/f|a|(Z)V|2|1|ENTRY",
                t330.hookSpecs.get("SAVE_WORLD"));
        eq("0330 WORLD_CTOR", "net/minecraft/a/a/f|<init>|"
                + "(Ljava/io/File;Ljava/lang/String;)V|1|1|ENTRY",
                t330.hookSpecs.get("WORLD_CTOR"));
        eq("0330 GIANT_CTOR", "net/minecraft/a/c/a/a|<init>|(Lnet/minecraft/a/a/f;)V"
                + "|1|0|NEW_CTOR|net/minecraft/a/c/a/e", t330.hookSpecs.get("GIANT_CTOR"));
        eq("0330 ITEM_PLACE", "net/minecraft/a/b/d|a|(Lnet/minecraft/a/b/k;"
                + "Lnet/minecraft/a/a/f;IIII)Z|17|1|REPLACE",
                t330.hookSpecs.get("ITEM_PLACE"));
        HookTargets.activate("inf-20100330");
        HookTargets.Target[] pl330 = HookTargets.forClass("net/minecraft/a/b/d");
        ok(pl330.length == 1 && HookTargets.ITEM_PLACE.equals(pl330[0].hookId)
                && "a".equals(pl330[0].methodName)
                && "(Lnet/minecraft/a/b/k;Lnet/minecraft/a/a/f;IIII)Z".equals(pl330[0].desc)
                && pl330[0].access == 0x0011 && pl330[0].expectedHits == 1
                && pl330[0].injectMode == HookTargets.REPLACE,
                "0330 ITEM_PLACE REPLACE woven");
        ok(HookTargets.forClass("net/minecraft/a/a/f").length == 2,
                "0330 World group SAVE_WORLD+WORLD_CTOR");
        ok(HookTargets.forClass("net/minecraft/client/c/l").length == 0,
                "0330 no era c/l HUD leak");
        System.out.println("A2TableInfdevProtoTest PASS (" + checks + " checks)");
    }
}
