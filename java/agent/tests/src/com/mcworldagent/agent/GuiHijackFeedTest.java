package com.mcworldagent.agent;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.mcworldagent.storage.NbtWriter;

import net.minecraft.client.a;
import net.minecraft.client.c.o;
import net.minecraft.client.c.r;

/**
 * [L-48c] GuiHijack 无头腿：假 0313 屏类（rootgui）直接驱动 feed/onAction——
 * 五槽探测/喂数据（"- empty -"+enabled 腿）/button[5] 隐藏/Cancel 回父屏/
 * save 冲突拒写/load 关屏提交/liveSeed 直读。织入冒烟=GuiHijackInjectTest。
 */
public final class GuiHijackFeedTest {

    private static int checks;
    private static int fails;

    private static void ok(boolean cond, String name) {
        checks++;
        if (!cond) {
            fails++;
            System.out.println("FAIL " + name);
        }
    }

    /** 假世界（仅 java.util.Random 字段面）。 */
    static final class FakeWorld {
        final Random rand = new Random(12345L);
    }

    private static void writeLevel(File dir, String version, String origin, boolean withMca) throws Exception {
        dir.mkdirs();
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("RandomSeed", Long.valueOf(7L));
        if (withMca) {
            Map<String, Object> mca = new LinkedHashMap<String, Object>();
            mca.put("Origin", origin);
            mca.put("Version", version);
            mca.put("Mode", "captured");
            List<Object> streams = new ArrayList<Object>();
            streams.add(Long.valueOf(1L));
            mca.put("Streams", streams);
            data.put("MCA", mca);
        }
        Map<String, Object> root = new LinkedHashMap<String, Object>();
        root.put("Data", data);
        java.nio.file.Files.write(new File(dir, "level.dat").toPath(), NbtWriter.writeGz("", root));
    }

    public static void main(String[] args) throws Exception {
        File tmp = java.nio.file.Files.createTempDirectory("mcagui").toFile();
        File saves = new File(tmp, "saves");
        String mine = VersionRegistry.current().versionId;
        writeLevel(new File(saves, "World1"), mine, "net.minecraft.a.a.c.a.a", true); // ours
        writeLevel(new File(saves, "World2"), "b1.7.3", "x", true); // foreign version
        writeLevel(new File(saves, "World3"), null, null, false);  // native (no MCA)
        // World4/5 absent

        StringWriter sw = new StringWriter();
        PrintWriter prev = MCAHooks.out;
        MCAHooks.out = new PrintWriter(sw, true);
        try {
            loadLeg(tmp, sw);
            saveLeg(tmp, sw);
            ok(GuiHijack.liveSeed(new FakeWorld()) == 12345L, "liveSeed direct read");
            ok(GuiHijack.liveSeed(new Object()) == 0L, "liveSeed loud fallback");
            // [L-48e bugfix 回归腿] saveExport detail=大数组 JSON：MiniJson 4KB/数组
            // 双闸必炸（活体 IAE:"size" 实锤），SaveAssemble.parse 必须吃下。
            StringBuilder big = new StringBuilder("{\"time\":7,\"spawnX\":1,\"spawnY\":64,"
                    + "\"spawnZ\":2,\"chunks\":[");
            for (int t = 0; t < 400; t++) {
                big.append(t == 0 ? "" : ",").append("{\"x\":").append(t)
                        .append(",\"z\":0,\"blocks\":\"1:32768\"}");
            }
            big.append("]}");
            Map<String, Object> pm = com.mcworldagent.storage.SaveAssemble.parse(big.toString());
            ok(pm.size() == 5 && pm.get("chunks") instanceof List, "SaveAssemble.parse big array");
            boolean miniBlew = false;
            try {
                MiniJson.parse(big.toString());
            } catch (IllegalArgumentException e) {
                miniBlew = true;
            }
            ok(miniBlew, "MiniJson size-gate = old bug proof");

            // [L-48f CCE 回归腿] shape 必须按屏类缓存：先喂 save 屏（c.o，其
            // setLevels 覆写体 declaring=c.o）再喂 load 屏（c.e）——全局单 shape
            // 时 c.o.a(String[]) invoke c.e 实例=IAE(ClassCastException) 整屏
            // DISABLED（活体 138478ms 实锤）。
            GuiHijack.resetForTest();
            net.minecraft.client.d mcx = mkMc(tmp);
            net.minecraft.client.c.i par = new net.minecraft.client.c.i();
            o scrS = new o(par);
            scrS.b = mcx;
            scrS.c = 854;
            scrS.d = 480;
            scrS.e = new ArrayList<Object>();
            scrS.initGuiFake();
            GuiHijack.onScreenTick(scrS);
            int mark = sw.toString().length();
            net.minecraft.client.c.e scrL = new net.minecraft.client.c.e(par);
            scrL.b = mcx;
            scrL.c = 854;
            scrL.d = 480;
            scrL.e = new ArrayList<Object>();
            scrL.initGuiFake();
            GuiHijack.onScreenTick(scrL);
            String tail = sw.toString().substring(mark);
            ok(tail.contains("GUI_FEED save=false"), "load screen fed after save screen");
            ok(!tail.contains("GUI_HIJACK_DISABLED"), "o->e switch survives (per-class shape)");
            // ours 判别键=Version（Origin=噪声来源类名不再误比）：World1 ours ✓
            ok(tail.contains("ours=10000"), "ours via MCA.Version");

            // [L-48f8 幽灵按钮回归腿] sidecar "-" 回包伪装：基类 setLevels 对
            // names="-" 置 slot.enabled=false+visible=true=[5].d=true——enabled
            // 恰满足旧双约束（槽0假+Cancel真）=误钉→压隐变禁用=disabled 样式幽灵。
            // 三约束（+[5] 假）必须拒误钉：[5] 保持 enabled、走 fallback 改文腿。
            GuiHijack.resetForTest();
            net.minecraft.client.d mcy = mkMc(tmp);
            net.minecraft.client.c.i pary = new net.minecraft.client.c.i();
            net.minecraft.client.c.e scry = new net.minecraft.client.c.e(pary);
            scry.b = mcy;
            scry.c = 854;
            scry.d = 480;
            scry.e = new ArrayList<Object>();
            scry.initGuiFake();
            scry.setLevelsFake(new String[] { "-", "-", "-", "-", "-" });
            mark = sw.toString().length();
            GuiHijack.onScreenTick(scry);
            r by5 = (r) scry.e.get(5);
            ok(by5.c, "btn5 stays enabled under dash packet");
            // [L-48j] load 屏 [5]=Delete 入口（visible+enabled 常开，文本每帧写）
            ok("Delete World".equals(by5.a), "load btn5 = Delete entry under dash packet");
            ok(!sw.toString().substring(mark).contains("GUI_HIJACK_DISABLED"), "dash packet no crash");

            // [L-48j Delete World 回归腿] 三击状态机+执行+保护（判决=复用[5]
            // 零新对象；save 屏 [5] 维持弃用）。fixture：World2=foreign 占用。
            GuiHijack.resetForTest();
            MCAHooks.capturedWorld = null;
            net.minecraft.client.d mcz = mkMc(tmp);
            net.minecraft.client.c.i parz = new net.minecraft.client.c.i();
            net.minecraft.client.c.e scrz = new net.minecraft.client.c.e(parz);
            scrz.b = mcz;
            scrz.c = 854;
            scrz.d = 480;
            scrz.e = new ArrayList<Object>();
            scrz.initGuiFake();
            GuiHijack.onScreenTick(scrz);
            r b5 = (r) scrz.e.get(5);
            r b1 = (r) scrz.e.get(1); // World2（foreign 占用）
            r b6 = (r) scrz.e.get(6); // Cancel/No
            ok("Delete World".equals(b5.a), "load screen btn5 = Delete World entry");
            GuiHijack.onAction(scrz, b5); // 第一击=ARM 选靶
            ok(String.valueOf(scrz.a).contains("pick a slot"), "arm title prompt");
            GuiHijack.onScreenTick(scrz); // 按钮文本=每帧 apply 刷（推进一帧）
            ok("Delete: pick a slot".equals(b5.a), "arm btn5 prompt text");
            GuiHijack.onAction(scrz, b1); // 第二击=选 World2 → 0327 确认屏态
            ok(String.valueOf(scrz.a).contains("Are you sure you want to delete World2?"),
                    "0327 confirm title");
            GuiHijack.onScreenTick(scrz);
            ok("Yes! Delete World2".equals(b5.a), "confirm btn5 = Yes text");
            ok("No".equals(b6.a), "confirm Cancel = No text");
            GuiHijack.onAction(scrz, b1); // 确认态点槽=换靶非执行（执行只认 Yes）
            MCAHooks.onTick();
            ok(!sw.toString().contains("GUI_DELETE_OK"), "slot click in confirm = no execute");
            GuiHijack.onAction(scrz, b5); // Yes! = 执行
            MCAHooks.onTick();
            ok(sw.toString().contains("GUI_DELETE_OK"), "Yes deletes on tick");
            ok(!new File(saves, "World2").exists(), "World2 dir gone");
            mark = sw.toString().length();
            GuiHijack.onScreenTick(scrz); // 下帧 reprobe
            ok(sw.toString().substring(mark).contains("slots=10100"), "reprobe after delete");
            ok("Delete World".equals(b5.a) && "Cancel".equals(b6.a),
                    "texts restored after delete (idle)");
            // No 腿+保护腿：重建 World2，capturedWorld 注入（无 File 字段=保守拒删）
            writeLevel(new File(saves, "World2"), "b1.7.3", "x", true);
            MCAHooks.capturedWorld = new Object();
            GuiHijack.resetForTest(); // 等价 1s probe 节流过期=重探见 World2
            GuiHijack.onScreenTick(scrz);
            GuiHijack.onAction(scrz, b5); // ARM
            GuiHijack.onAction(scrz, b1); // 确认态
            int submitsBefore = countSubmits(sw);
            GuiHijack.onAction(scrz, b6); // No=解除（屏留开、目录存活）
            ok(countSubmits(sw) == submitsBefore, "No queues nothing");
            GuiHijack.onScreenTick(scrz);
            ok("Delete World".equals(b5.a) && "Cancel".equals(b6.a), "idle texts after No");
            GuiHijack.onAction(scrz, b5); // 重新 ARM
            GuiHijack.onAction(scrz, b1); // 确认态
            GuiHijack.onAction(scrz, b5); // Yes=执行
            MCAHooks.onTick();
            // [L-48k-bugfix 判决同步] 两锚皆不可判（capturedWorld 无 File 字段
            // +guiLoadedDir=null）=放行删他槽（旧"保守拒删"翻案=活体实锤已去
            // 新界仍拒删 World4；0316 World 无 File 字段形制=恒拒 bug 源）。
            ok(sw.toString().contains("GUI_DELETE_OK"), "undecidable current-world = allowed");
            ok(!new File(saves, "World2").exists(), "allowed delete removes dir");
            // 权威锚腿（L-48k-bugfix）：guiLoadedDir=World2（doLoad 记账形制）
            // → Yes=REJECT+目录存活。
            writeLevel(new File(saves, "World2"), "b1.7.3", "x", true);
            MCAHooks.guiLoadedDir = new File(saves, "World2");
            GuiHijack.resetForTest(); // 重 probe 见 World2
            GuiHijack.onScreenTick(scrz);
            GuiHijack.onAction(scrz, b5); // ARM
            GuiHijack.onAction(scrz, b1); // 确认态
            GuiHijack.onAction(scrz, b5); // Yes=执行
            MCAHooks.onTick();
            ok(sw.toString().contains("GUI_DELETE_REJECT"), "guiLoadedDir anchor rejects");
            ok(new File(saves, "World2").exists(), "protected dir survives");
            // [L-62d 拒删回显] 活体"拒删时无提示"=旧腿静默失败。新腿=Yes! 执行被拒
            // 时回写屏题 "Delete refused: <原因>"（屏留开态可见）。
            ok(String.valueOf(scrz.a).contains("Delete refused: current world"),
                    "refused delete echoes on screen title");
            MCAHooks.capturedWorld = null;
            MCAHooks.guiLoadedDir = null;

            // [L-62 NPE 回归腿] 活体栈=GuiHijack:349 new File(null)：旧 feed 清账腿
            // size>8 时 savesDir.clear() 连当前屏一起清，tick 同屏路径不回写 →
            // 第 9+ 个屏实例点击必 NPE → 整劫持面 DISABLED。新腿=清账保当前屏。
            GuiHijack.resetForTest();
            net.minecraft.client.d mcn = mkMc(tmp);
            net.minecraft.client.c.i parn = new net.minecraft.client.c.i();
            net.minecraft.client.c.e scrn = null;
            for (int i = 0; i < 9; i++) { // 每轮新实例=每轮 feed+触发上限清账
                scrn = new net.minecraft.client.c.e(parn);
                scrn.b = mcn;
                scrn.c = 854;
                scrn.d = 480;
                scrn.e = new ArrayList<Object>();
                scrn.initGuiFake();
                GuiHijack.onScreenTick(scrn);
            }
            int submitsN = countSubmits(sw);
            GuiHijack.onAction(scrn, (r) scrn.e.get(0)); // 点占用槽 World1
            ok(countSubmits(sw) == submitsN + 1, "slot click after 9-screen churn submits");
            ok(!sw.toString().contains("GUI_HIJACK_DISABLED"), "cap-clear keeps current screen (no NPE)");

            // [L-5x 0325 载体退路腿] discoverLoadWorld 结构发现（World 形状=public
            // 无参构造+Random+List 声明；c.i 屏基类无 Random=零假阳）+carrierEnter
            // 序列（a(null) 卸界→a(new World()) 进界）。活测=0325 GUI 点槽 GUI_LOAD_OK。
            GuiHijack.Shape sf = new GuiHijack.Shape();
            sf.mcF = net.minecraft.client.c.i.class.getDeclaredField("b");
            GuiHijack.discoverLoadWorld(sf);
            ok(sf.loadWorld != null, "fallback a(World)V discovered");
            ok(sf.worldClass == net.minecraft.a.a.g.class, "fallback World class resolved");
            net.minecraft.client.d mcf = mkMc(tmp);
            ok(GuiHijack.carrierEnter(sf, mcf), "carrierEnter fallback true");
            ok(mcf.unloadCount == 1, "fallback unloads first");
            ok(mcf.loaded != null, "fallback enters fresh world");
            ok(!GuiHijack.carrierEnter(new GuiHijack.Shape(), mcf), "no carrier = loud false");
        } finally {
            MCAHooks.out = prev;
        }
        System.out.println((fails == 0 ? "PASS" : "FAIL") + " GuiHijackFeedTest checks="
                + checks + " fails=" + fails);
        System.exit(fails == 0 ? 0 : 1);
    }

    private static int countSubmits(StringWriter sw) {
        String s = sw.toString();
        int n = 0;
        int i = s.indexOf("SUBMIT");
        while (i >= 0) {
            n++;
            i = s.indexOf("SUBMIT", i + 1);
        }
        return n;
    }

    private static net.minecraft.client.d mkMc(File tmp) {
        net.minecraft.client.d mc = new net.minecraft.client.d();
        mc.z = tmp;
        mc.p = new a();
        return mc;
    }

    private static void loadLeg(File tmp, StringWriter sw) throws Exception {
        GuiHijack.resetForTest();
        net.minecraft.client.d mc = mkMc(tmp);
        net.minecraft.client.c.i parent = new net.minecraft.client.c.i();
        net.minecraft.client.c.e scr = new net.minecraft.client.c.e(parent);
        scr.b = mc;
        scr.c = 854;
        scr.d = 480;
        scr.e = new ArrayList<Object>();
        scr.initGuiFake();

        GuiHijack.onScreenTick(scr);
        String log = sw.toString();
        ok(log.contains("GUI_FEED save=false slots=11100 ours=10000"), "load feed probe");
        if (fails > 0) {
            System.out.println("---- feed log ----\n" + log + "\n------------------");
        }
        List<?> btns = scr.e;
        r b0 = (r) btns.get(0);
        r b1 = (r) btns.get(1);
        r b2 = (r) btns.get(2);
        r b3 = (r) btns.get(3);
        r b5 = (r) btns.get(5);
        r b6 = (r) btns.get(6);
        ok("World1".equals(b0.a) && b0.c, "slot0 ours named+enabled");
        ok("World2".equals(b1.a) && b1.c, "slot1 foreign named+enabled(read ok)");
        ok("World3".equals(b2.a), "slot2 native named");
        ok("- empty -".equals(b3.a) && !b3.c, "slot3 '- empty -' disabled (0327 semantics)");
        // [L-48j] load 屏 [5]=Delete World 入口（visible 常开，FileDialog 腿已死）
        ok(b5.d, "button[5] Delete entry stays visible");
        ok("Delete World".equals(b5.a), "button[5] Delete text");
        ok(b6.d && b6.c && "Cancel".equals(b6.a), "Cancel kept");

        // Cancel → 回父屏
        GuiHijack.onAction(scr, b6);
        ok(mc.shown == parent, "cancel shows parent");

        // load 占用槽 → 关屏+提交（[L-48i] 载体进界腿：drain 内 a(IIII) 同步建
        // 空界→capturedWorld 更→注入新世界；无头=钩不跑 capturedWorld 恒 null
        // =响亮 GUI_LOAD_ERROR，但 carrier 必须已被调用=旧界内换 provider 弃证）
        GuiHijack.onAction(scr, b0);
        ok(mc.shown == null, "load closes screen");
        ok(sw.toString().contains("SUBMIT"), "load task queued");
        // [L-48i2] 模拟 run() 守卫在关屏→drain 间隙立标题界面（theWorld==null
        // 期）——doLoad finally 必须同帧压回 null=不回弹。
        mc.shown = parent;
        MCAHooks.onTick();
        ok(sw.toString().contains("GUI_LOAD_ERROR"), "load leg executes on tick");
        ok(mc.carrier == 1, "carrier a(IIII) invoked (no in-place provider swap)");
        ok(mc.shown == null, "guard-raised main menu closed after load");

        // load 空槽（enabled=false 双保险=静默无提交）
        int submits = countSubmits(sw);
        GuiHijack.onAction(scr, b3);
        ok(countSubmits(sw) == submits, "empty slot action queues nothing");

        // [L-48f] setLevels 竞态退化腿（活体 sidecar 复活=listmaps 回包先喂=槽全显
        // →visible 不可判别）：feed 必须降级不 DISABLED，[5] 走改文标记腿。
        GuiHijack.resetForTest();
        net.minecraft.client.d mc2 = mkMc(tmp);
        net.minecraft.client.c.e scr2 = new net.minecraft.client.c.e(parent);
        scr2.b = mc2;
        scr2.c = 854;
        scr2.d = 480;
        scr2.e = new ArrayList<Object>();
        scr2.initGuiFake();
        for (Object bo : scr2.e) {
            ((r) bo).d = true; // 网络线程先喂=全置显
        }
        GuiHijack.onScreenTick(scr2);
        ok(!sw.toString().contains("GUI_HIJACK_DISABLED"), "race fallback survives");
        ok(sw.toString().contains("GUI_VISIBLE_UNDISCRIMINABLE"), "fallback logged");
        // [L-48j] load 屏 [5]=Delete 入口（visible 字段不参与=判别失败也常显可点）
        ok("Delete World".equals(((r) scr2.e.get(5)).a), "load btn5 Delete entry under race");
        ok("- empty -".equals(((r) scr2.e.get(3)).a) && !((r) scr2.e.get(3)).c,
                "feed legs intact under race");
        // [L-48f] 每帧压制腿：网络线程晚回包再喂垃圾名 → 下一帧必须盖回五槽。
        scr2.setLevelsFake(new String[] { "zzz-online-1", "zzz-online-2", "zzz-online-3", "zzz-online-4", "zzz-online-5" });
        GuiHijack.onScreenTick(scr2); // 同屏第二帧
        ok("World1".equals(((r) scr2.e.get(0)).a), "per-frame suppress overwrites late packet");
    }

    private static void saveLeg(File tmp, StringWriter sw) throws Exception {
        GuiHijack.resetForTest();
        net.minecraft.client.d mc = mkMc(tmp);
        net.minecraft.client.c.i parent = new net.minecraft.client.c.i();
        o scr = new o(parent);
        scr.b = mc;
        scr.c = 854;
        scr.d = 480;
        scr.e = new ArrayList<Object>();
        scr.initGuiFake();
        scr.b(); // 真身 o.b() 覆盖腿：[5] 文本="Save file..."（L-56 常灰态断言依赖）
        GuiHijack.onScreenTick(scr);
        ok(sw.toString().contains("GUI_FEED save=true"), "save feed");
        List<?> btns = scr.e;
        r b4 = (r) btns.get(4);
        ok("- empty -".equals(b4.a) && b4.c, "save empty slot enabled (create semantics)");
        // [L-56 用户判决常灰态] save 屏 [5]=enabled=false（标题屏 Play tutorial
        // level 同款 Notch 惯用法腿），可见=setLevels 每帧 [5].d=true 背书，
        // 原生文本不动（灰态本身=弃用语义，造字 "(off)" 废）。
        r b5s = (r) btns.get(5);
        ok(b5s.d, "save btn5 stays visible (setLevels 背书)");
        ok(!b5s.c, "save btn5 常灰态 enabled=false");
        ok("Save file...".equals(b5s.a), "save btn5 native text untouched");

        // save 冲突槽（World2 foreign）→ 拒写+改题预警，屏留开（无新 SUBMIT）
        int submits0 = countSubmits(sw);
        GuiHijack.onAction(scr, (r) btns.get(1));
        ok(String.valueOf(scr.a).contains("foreign, kept"), "save reject warns");
        ok(countSubmits(sw) == submits0, "reject queues nothing");
        ok(sw.toString().contains("GUI_SAVE_REJECT"), "GUI_SAVE_REJECT logged");

        // save 空槽 → 关屏+提交（无世界=GUI_SAVE_ERROR 记账腿）
        mc.shown = scr; // 防 reject 后 shown 恒 null 的假绿
        GuiHijack.onAction(scr, b4);
        ok(mc.shown == null, "save closes screen");
        MCAHooks.onTick();
        if (!sw.toString().contains("GUI_SAVE_ERROR")) {
            System.out.println("---- save leg log tail ----\n"
                    + sw.toString().substring(Math.max(0, sw.toString().length() - 900))
                    + "\n---------------------------");
        }
        ok(sw.toString().contains("GUI_SAVE_ERROR"), "save leg executes on tick");
    }
}
