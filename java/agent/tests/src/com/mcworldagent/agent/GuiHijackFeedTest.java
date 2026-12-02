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

    private static void writeLevel(File dir, String origin, boolean withMca) throws Exception {
        dir.mkdirs();
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("RandomSeed", Long.valueOf(7L));
        if (withMca) {
            Map<String, Object> mca = new LinkedHashMap<String, Object>();
            mca.put("Origin", origin);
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
        writeLevel(new File(saves, "World1"), mine, true);   // ours
        writeLevel(new File(saves, "World2"), "b1.7.3", true); // foreign origin
        writeLevel(new File(saves, "World3"), null, false);  // native (no MCA)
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
        ok(!b5.d, "button[5] FileDialog hidden");
        ok(b6.d && b6.c && "Cancel".equals(b6.a), "Cancel kept");

        // Cancel → 回父屏
        GuiHijack.onAction(scr, b6);
        ok(mc.shown == parent, "cancel shows parent");

        // load 占用槽 → 关屏+提交（无活体世界=响亮 GUI_LOAD_ERROR 记账腿）
        GuiHijack.onAction(scr, b0);
        ok(mc.shown == null, "load closes screen");
        ok(sw.toString().contains("SUBMIT"), "load task queued");
        MCAHooks.onTick();
        ok(sw.toString().contains("GUI_LOAD_ERROR"), "load leg executes on tick");

        // load 空槽（enabled=false 双保险=静默无提交）
        int submits = countSubmits(sw);
        GuiHijack.onAction(scr, b3);
        ok(countSubmits(sw) == submits, "empty slot action queues nothing");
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
        GuiHijack.onScreenTick(scr);
        ok(sw.toString().contains("GUI_FEED save=true"), "save feed");
        List<?> btns = scr.e;
        r b4 = (r) btns.get(4);
        ok("- empty -".equals(b4.a) && b4.c, "save empty slot enabled (create semantics)");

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
