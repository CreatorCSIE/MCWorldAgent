package com.mcworldagent.agent;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

import com.mcworldagent.storage.NbtReader;

// [Band 0 外挂 mclevel 批，账本 §129] 台架：0114 形制假件（rootb0）驱动
// McLevelCodec 存/载回环（0124 schema 逐键类型断言）+ GuiHijack Band 0
// 喂钮/点击路由/落盘回灌腿 + 五槽门负腿（era 表恒 false）。
public final class Band0McLevelTest {

    private static int checks;
    private static int fails;

    private static void ok(boolean cond, String name) {
        checks++;
        if (!cond) {
            fails++;
            System.out.println("FAIL " + name);
        }
    }

    /** 假玩家（[§144 翻案] 真 0110 EntityPlayer=a.a.b.a **extends** a.a.d=
     * EntityLiving 子类，javap 直证=假件同形；instanceof 单条件误写风险实演）。 */
    static final class P extends net.minecraft.a.a.d {
        P(net.minecraft.a.b.e w) {
            super(w);
        }
    }

    /** 假 EntityItem 形（真 a.a.a.b 直继 Entity=instanceof 天然排除腿）。 */
    static final class E extends net.minecraft.a.a.c {
    }

    private static net.minecraft.a.b.e mkWorld() {
        net.minecraft.a.b.e w = new net.minecraft.a.b.e();
        w.a = 16;
        w.b = 8;
        w.c = 4;
        int n = w.a * w.b * w.c;
        byte[] blocks = new byte[n];
        byte[] data = new byte[n];
        for (int i = 0; i < n; i++) {
            blocks[i] = (byte) (i % 64);
            data[i] = (byte) (i % 16);
        }
        w.setBlocks(blocks, data);
        w.d = 3;
        w.e = 2;
        w.f = 1;
        w.l = -40; // [§139] Floating 形制负 groundLevel
        w.k = -24; // waterLevel=ground+16 带内值
        w.h = 9;   // defaultFluid=waterMoving.id
        w.m = -16; // [§140] Floating 形制云层（cloudHeight=-16 支）
        // [§143] 颜色三键异值注入：证 save 走实值非兜底常量（n=sky/o=fog/p=cloud）
        w.n = 0x112233;
        w.o = 0x445566;
        w.p = 0x778899;
        P p = new P(w);
        p.f = 3.5f;
        p.g = 64.25f;
        p.h = 1.75f;
        w.q = p;
        // [§144] EntityMap 平表注入：玩家（真游戏玩家也在平表=entitylist 活证）+
        // 1 件 mob（a.a.d）+1 件 EntityItem 形干扰件 E。
        w.j = new net.minecraft.a.b.f(w.a, w.c, w.b);
        w.j.e.add(p);
        net.minecraft.a.a.d m1 = new net.minecraft.a.a.d(w);
        m1.f = 5.5f;
        m1.g = 41.25f;
        m1.h = 2.75f;
        m1.i = 0.125f;
        m1.j = -0.5f;
        m1.k = 0.25f;
        m1.l = 90.0f; // yawF=l
        m1.Q = 14; // [§151] healthF=Q 非默认值注入（真件 init-20，证 save 走实值）
        w.j.e.add(m1);
        E decoy = new E();
        decoy.f = 9.5f;
        w.j.e.add(decoy);
        return w;
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        ok(VersionRegistry.activate("in-20100114"), "activate 0114");
        VersionTable T = VersionRegistry.current();
        ok("v".equals(T.mclevelBlocksF), "mclevelBlocksF=v");
        ok("w".equals(T.mclevelDataF), "mclevelDataF=w");
        ok("a".equals(T.mclevelWidthF), "mclevelWidthF=a");
        ok("b".equals(T.mclevelLengthF), "mclevelLengthF=b");
        ok("c".equals(T.mclevelHeightF), "mclevelHeightF=c");
        ok("l".equals(T.envGroundF) && "k".equals(T.envWaterF) && "h".equals(T.envFluidF)
                && "m".equals(T.envCloudF), "env slots l/k/h/m (§139/§140)");
        ok("n".equals(T.envSkyColorF) && "o".equals(T.envFogColorF)
                && "p".equals(T.envCloudColorF), "color slots n/o/p (§143)");
        ok(McLevelCodec.active(), "codec active gate");
        String gs = T.hookSpecs.get("GUI_SCREEN");
        String ga = T.hookSpecs.get("GUI_ACTION");
        ok(gs != null && gs.startsWith("net/minecraft/client/b/g|d|()V"), "GUI_SCREEN spec b.g.d");
        ok(ga != null && ga.startsWith("net/minecraft/client/b/e|")
                && ga.endsWith("|REPLACE"), "GUI_ACTION spec b.e REPLACE");

        File tmp = java.nio.file.Files.createTempDirectory("mcab0").toFile();
        McLevelCodec.indexFileForTest = new File(tmp, "mca-seeds.json"); // §129 索引缝
        File f1 = new File(tmp, "round.mclevel");
        net.minecraft.a.b.e w = mkWorld();
        String path = McLevelCodec.save(w, f1);
        ok(new File(path).isFile(), "save wrote file");

        Map<String, Object> root = NbtReader.readGz(java.nio.file.Files.readAllBytes(f1.toPath()));
        ok(root.size() == 1 && root.get("MinecraftLevel") instanceof Map, "root=MinecraftLevel only");
        Map<String, Object> lvl = (Map<String, Object>) root.get("MinecraftLevel");
        ok(lvl.get("About") instanceof Map && lvl.get("Map") instanceof Map
                && lvl.get("Environment") instanceof Map && lvl.get("Entities") instanceof List
                && lvl.get("TileEntities") instanceof List, "five key groups");
        Map<String, Object> about = (Map<String, Object>) lvl.get("About");
        ok("MCAgent".equals(about.get("Author")), "Author=MCAgent self-mark");
        ok(about.get("CreatedOn") instanceof Long, "CreatedOn=Long");
        ok("round".equals(about.get("Name")), "Name=stripExt");
        Map<String, Object> map = (Map<String, Object>) lvl.get("Map");
        ok(map.get("Width") instanceof Short && ((Short) map.get("Width")).shortValue() == 16
                && ((Short) map.get("Length")).shortValue() == 8
                && ((Short) map.get("Height")).shortValue() == 4, "dims SHORT 16/8/4");
        byte[] rb = (byte[]) map.get("Blocks");
        byte[] rd = (byte[]) map.get("Data");
        ok(java.util.Arrays.equals(rb, w.blocksFake()), "Blocks payload equal");
        ok(java.util.Arrays.equals(rd, w.dataFake()), "Data payload equal");
        List<Object> sp = (List<Object>) map.get("Spawn");
        ok(sp.size() == 3 && sp.get(0) instanceof Short && ((Short) sp.get(0)).shortValue() == 3
                && ((Short) sp.get(1)).shortValue() == 2 && ((Short) sp.get(2)).shortValue() == 1,
                "Spawn=List[3xShort]");
        ok(((List<Object>) lvl.get("TileEntities")).isEmpty() && !map.containsKey("TileEntities"),
                "TileEntities top-level empty (0124 件 573 实锤)");
        Map<String, Object> env = (Map<String, Object>) lvl.get("Environment");
        ok(env.get("SkyColor") instanceof Integer && ((Integer) env.get("SkyColor")).intValue() == 0x112233,
                "SkyColor int real value n (§143)");
        // [§143] 云/雾=实值且字母正名（o=Fog/p=Cloud，翻案 §129 旧注误标）
        ok(((Integer) env.get("CloudColor")).intValue() == 0x778899
                && ((Integer) env.get("FogColor")).intValue() == 0x445566,
                "CloudColor=p FogColor=o real values (§143 rename)");
        ok(env.get("SkyBrightness") instanceof Byte && ((Byte) env.get("SkyBrightness")).byteValue() == 100,
                "SkyBrightness byte 100");
        ok(env.get("CloudHeight") instanceof Short
                && ((Short) env.get("CloudHeight")).shortValue() == -16,
                "CloudHeight short real value -16 (§140)");
        // [§139] 边界三键=实值非 0：负 ground 保符号（short 截断）+fluid byte
        ok(env.get("SurroundingGroundHeight") instanceof Short
                && ((Short) env.get("SurroundingGroundHeight")).shortValue() == -40
                && ((Short) env.get("SurroundingWaterHeight")).shortValue() == -24
                && env.get("SurroundingWaterType") instanceof Byte
                && ((Byte) env.get("SurroundingWaterType")).byteValue() == 9,
                "env boundary real values -40/-24/9 (neg ground sign kept)");
        List<Object> ents = (List<Object>) lvl.get("Entities");
        ok(ents.size() == 2, "Entities=LocalPlayer+Mob (player-in-table identity-excluded"
                + " + EntityItem instanceof-excluded, §144)");
        Map<String, Object> pe = (Map<String, Object>) ents.get(0);
        List<Object> pos = (List<Object>) pe.get("Pos");
        ok("LocalPlayer".equals(pe.get("id")) && ((Float) pos.get(0)) == 3.5f
                && ((Float) pos.get(1)) == 64.25f && ((Float) pos.get(2)) == 1.75f,
                "LocalPlayer id+Pos floats");
        // [§144] mob 条目形制：id="Mob" 恒串+Pos/Motion List[F×3]+Rotation[yaw,0]
        Map<String, Object> me = (Map<String, Object>) ents.get(1);
        List<Object> mpos = (List<Object>) me.get("Pos");
        List<Object> mmot = (List<Object>) me.get("Motion");
        List<Object> mrot = (List<Object>) me.get("Rotation");
        ok("Mob".equals(me.get("id")) && mpos.size() == 3 && mmot.size() == 3
                && mrot.size() == 2
                && ((Float) mpos.get(0)) == 5.5f && ((Float) mpos.get(1)) == 41.25f
                && ((Float) mpos.get(2)) == 2.75f
                && ((Float) mmot.get(0)) == 0.125f && ((Float) mmot.get(1)) == -0.5f
                && ((Float) mmot.get(2)) == 0.25f
                && ((Float) mrot.get(0)) == 90.0f && ((Float) mrot.get(1)) == 0f
                && me.get("Health") instanceof Integer
                && ((Integer) me.get("Health")).intValue() == 14,
                "Mob id+Pos/Motion floats+Rotation [yaw,0]+Health int (§144/§151)");

        // 回灌腿
        net.minecraft.client.d mc = new net.minecraft.client.d();
        java.lang.reflect.Method enter = McLevelCodec.findEnterLeg(mc.getClass(), "v");
        ok(enter != null, "findEnterLeg on fake mc");
        ok(McLevelCodec.findEnterLeg(net.minecraft.client.b.g.class, "v") == null,
                "negative: screen class has no enter leg");
        String lp = McLevelCodec.loadAndEnter(mc, enter, f1);
        ok(lp.equals(f1.getAbsolutePath()), "load returns path");
        ok(mc.entered == 1 && mc.d != null && mc.d != w, "enter leg invoked, new instance");
        net.minecraft.a.b.e w2 = mc.d;
        ok(w2.a == 16 && w2.b == 8 && w2.c == 4, "dims re-pinned");
        ok(java.util.Arrays.equals(w2.blocksFake(), w.blocksFake()), "blocks re-pinned");
        ok(java.util.Arrays.equals(w2.dataFake(), w.dataFake()), "data re-pinned");
        ok(w2.d == 3 && w2.e == 2 && w2.f == 1, "spawn re-pinned");
        ok(w2.l == -40 && w2.k == -24 && w2.h == 9, "env boundary re-pinned (§139)");
        ok(w2.m == -16, "cloudHeight re-pinned (§140)");
        ok(w2.n == 0x112233 && w2.o == 0x445566 && w2.p == 0x778899,
                "colors re-pinned n/o/p (§143)");
        ok(w2.j != null && w2.called == 1, "a()V rebuild leg ran via enter");
        // [§144] mob 回灌三腿对榫：spawnEntity 入新界平表（干扰件无 Mob id=不回灌）、
        // setPosRot 自解析腿记账、Motion/yaw 回填、attachAI 挂 AILiving。
        ok(w2.j.e.size() == 1 && w2.spawned == 1, "mob reflow: 1 spawned into new flat table");
        net.minecraft.a.a.d m2 = (net.minecraft.a.a.d) w2.j.e.get(0);
        ok(m2.posRotCalls == 1 && m2.f == 5.5f && m2.g == 41.25f && m2.h == 2.75f
                && m2.l == 90.0f, "mob pos+yaw via setPosRot leg (§144)");
        ok(m2.i == 0.125f && m2.j == -0.5f && m2.k == 0.25f, "motion re-pinned (§144)");
        ok(m2.Q == 14, "health re-pinned via Health key=14 (§151)");
        ok(m2.ai != null && m2.world == w2, "AILiving attached + ctor(World) bound new world");

        // GuiHijack Band 0 喂钮/路由
        StringWriter sw = new StringWriter();
        PrintWriter prev = MCAHooks.out;
        MCAHooks.out = new PrintWriter(sw, true);
        try {
            GuiHijack.resetForTest();
            net.minecraft.client.b.g par = new net.minecraft.client.b.g();
            net.minecraft.client.b.e scrL = new net.minecraft.client.b.e(par);
            scrL.b = mc;
            scrL.initGuiFake();
            GuiHijack.onScreenTick(scrL);
            GuiHijack.onScreenTick(scrL);
            String log = sw.toString();
            ok(!log.contains("GUI_HIJACK_DISABLED"), "load screen feed no DISABLED: "
                    + (log.contains("GUI_HIJACK_DISABLED") ? log : ""));
            @SuppressWarnings("unchecked")
            java.util.List<Object> btns = (java.util.List<Object>) scrL.e;
            net.minecraft.client.b.p b5 = (net.minecraft.client.b.p) btns.get(5);
            ok(b5.d && b5.c, "id5 revived visible+enabled");
            ok("Load file...".equals(b5.a), "id5 native text untouched");
            ok(GuiHijack.shapeForTest().btnVisibleF != null
                    && GuiHijack.shapeForTest().btnEnabledF != null,
                    "band0 diff-rule pinned visible+enabled");
            net.minecraft.client.b.p b0 = (net.minecraft.client.b.p) btns.get(0);
            ok(b0.d && b0.c, "slot0 untouched (live true/true shape)");
            // 点击路由：id0 吞 / Cancel 回父屏
            mc.n = scrL;
            GuiHijack.onAction(scrL, (net.minecraft.client.b.p) btns.get(0));
            ok(mc.n == scrL, "id0 swallowed");
            GuiHijack.onAction(scrL, (net.minecraft.client.b.p) btns.get(6));
            ok(mc.n == par, "Cancel back to parent");
            // save 屏喂+落盘腿（对话框缝=applyBand0File 直驱）
            net.minecraft.client.b.n scrS = new net.minecraft.client.b.n(par);
            scrS.b = mc;
            scrS.initGuiSaveFake();
            GuiHijack.onScreenTick(scrS);
            net.minecraft.client.b.p s5 = (net.minecraft.client.b.p) ((java.util.List<?>) scrS.e).get(5);
            ok(s5.d && "Save file...".equals(s5.a), "save screen id5 text untouched");
            MCAHooks.capturedWorld = w;
            MCAHooks.bindLoadedSeed(w, 123456789L); // §129 模拟 GEN_SEED 捕获在案
            File f2 = new File(tmp, "gui-save.mclevel");
            GuiHijack.applyBand0File(scrS, GuiHijack.shapeForTest(), mc, true, f2);
            ok(f2.isFile(), "gui save wrote file");
            ok(sw.toString().contains("GUI_SAVE_OK mclevel="), "gui save log");
            ok(sw.toString().contains("SEED_INDEX_WRITE") && sw.toString().contains("ok=true"),
                    "seed index registered on save");
            ok("Saving level".equals(mc.o.title) && mc.o.renders >= 1
                    && "Writing..".equals(mc.o.line), "band0 progress screen era-aligned");
            ok(mc.n == null, "screen closed after save");
            // load 屏回灌腿（重喂 load 屏=shape 切回 b.e 类缓存件）
            MCAHooks.bindLoadedSeed(new Object(), -7L); // 毒绑定=证回绑非陈旧
            int before = mc.entered;
            GuiHijack.onScreenTick(scrL);
            GuiHijack.applyBand0File(scrL, GuiHijack.shapeForTest(), mc, false, f2);
            ok(mc.entered == before + 1, "gui load entered new world");
            ok(sw.toString().contains("SEED_INDEX_HIT") && sw.toString().contains("seed=123456789"),
                    "seed index rebound on load");
            ok(mc.d.a == 16 && java.util.Arrays.equals(mc.d.blocksFake(), w.blocksFake()),
                    "gui load world pinned");
            ok(mc.d.l == -40 && mc.d.k == -24 && mc.d.h == 9, "gui load env re-pinned (§139)");
            ok(mc.d.m == -16, "gui load cloud re-pinned (§140)");
            ok(mc.d.n == 0x112233 && mc.d.o == 0x445566 && mc.d.p == 0x778899,
                    "gui load colors re-pinned (§143)");
            ok(sw.toString().contains("GUI_LOAD_OK mclevel="), "gui load log");
            ok("Loading level".equals(mc.o.title) && "Reading..".equals(mc.o.line),
                    "band0 load progress era-aligned");
            ok(!sw.toString().contains("GUI_HIJACK_DISABLED"), "no DISABLED across legs");
            // [b0w114b 翻案] drain 形制：对话框线程交接=pendingFile → 下一帧 tickBand0 执行
            File f3 = new File(tmp, "drain-save.mclevel");
            GuiHijack.pendingSave = true;
            GuiHijack.pendingFile = f3;
            GuiHijack.onScreenTick(scrS);
            ok(f3.isFile() && GuiHijack.pendingFile == null, "drain applied + consumed");
            int b2 = mc.entered;
            GuiHijack.pendingSave = false;
            GuiHijack.pendingFile = f3;
            GuiHijack.onScreenTick(scrL);
            ok(mc.entered == b2 + 1, "drain load entered");
        } finally {
            GuiHijack.onScreenTick(null); // broken 门复位无害（null 直返）
            MCAHooks.out = prev;
        }

        // 负腿：era 表恒不激活
        ok(VersionRegistry.activate("inf-20100327"), "activate 0327");
        ok(!McLevelCodec.active(), "era table = codec off");

        System.out.println("Band0McLevelTest checks=" + checks + " fails=" + fails);
        if (fails > 0) {
            System.exit(1);
        }
    }
}
