// [B5-ARCHIVE 2026-11-22] headless test archived from %TEMP%\mcaut (source batch: storage module); run via java/agent/tests/run.ps1
package storage;

import com.mcworldagent.storage.ChunkExport;
import com.mcworldagent.storage.NbtReader;
import com.mcworldagent.storage.NbtWriter;
import com.mcworldagent.storage.RegionStore;
import com.mcworldagent.storage.SaveAssemble;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

/**
 * chunk-export 无头测试（temp，不入库）。纯 main，断言计数输出。
 */
public class StorageTest {

    static int pass = 0, fail = 0;

    static void ok(boolean c, String name) {
        if (c) { pass++; } else { fail++; System.out.println("FAIL: " + name); }
    }

    // ---- tiny NBT writer (test fixture) ----
    static ByteArrayOutputStream bo = new ByteArrayOutputStream();
    void w(int v) { bo.write(v); }
    void w16(int v) { w(v >> 8 & 255); w(v & 255); }
    void w32(int v) { w16(v >> 16 & 65535); w16(v & 65535); }
    void w64(long v) { w32((int) (v >> 32)); w32((int) v); }
    void ws(String s) throws IOException {
        byte[] b = s.getBytes("UTF-8");
        w16(b.length);
        bo.write(b);
    }
    void tagByte(String k, byte v) throws IOException { w(1); ws(k); w(v); }
    void tagShort(String k, short v) throws IOException { w(2); ws(k); w16(v); }
    void tagInt(String k, int v) throws IOException { w(3); ws(k); w32(v); }
    void tagLong(String k, long v) throws IOException { w(4); ws(k); w64(v); }
    void tagBytes(String k, byte[] v) throws IOException { w(7); ws(k); w32(v.length); bo.write(v); }
    void tagStr(String k, String v) throws IOException { w(8); ws(k); ws(v); }

    byte[] gzip(byte[] raw) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        GZIPOutputStream g = new GZIPOutputStream(o);
        g.write(raw);
        g.close();
        return o.toByteArray();
    }

    void testAllTagTypes() throws Exception {
        bo = new ByteArrayOutputStream();
        w(10); ws("");
        tagByte("b", (byte) -7);
        tagShort("s", (short) 300);
        tagInt("i", 70000);
        tagLong("l", 5000000000L);
        w(5); ws("f"); w32(Float.floatToIntBits(1.5f));
        w(6); ws("d"); w64(Double.doubleToLongBits(2.25));
        tagBytes("ba", new byte[]{1, 2, 3});
        tagStr("st", "hello");
        w(9); ws("li"); w(10); w32(2); // list<compound> of 2 — elements carry NO type/name prefix
        tagInt("k", 1); w(0);
        tagInt("k", 2); w(0);
        w(0); // end root
        Map<String, Object> root = NbtReader.readGz(gzip(bo.toByteArray()));
        ok(((Byte) root.get("b")) == (byte) -7, "tag1 byte");
        ok(((Short) root.get("s")) == 300, "tag2 short");
        ok(((Integer) root.get("i")) == 70000, "tag3 int");
        ok(((Long) root.get("l")) == 5000000000L, "tag4 long");
        ok(((Float) root.get("f")) == 1.5f, "tag5 float");
        ok(((Double) root.get("d")) == 2.25, "tag6 double");
        ok(java.util.Arrays.equals((byte[]) root.get("ba"), new byte[]{1, 2, 3}), "tag7 bytes");
        ok("hello".equals(root.get("st")), "tag8 str");
        List<?> li = (List<?>) root.get("li");
        ok(li.size() == 2 && ((Integer) ((Map) li.get(1)).get("k")) == 2, "tag9 list<compound>");
        w(11); // int array tag at top-level of a fresh doc
        bo = new ByteArrayOutputStream();
        w(10); ws("");
        w(11); ws("ia"); w32(2); w32(5); w32(-5);
        w(0);
        Map<String, Object> r2 = NbtReader.readGz(gzip(bo.toByteArray()));
        ok(java.util.Arrays.equals((int[]) r2.get("ia"), new int[]{5, -5}), "tag11 intarr");
    }

    void testTruncated() throws Exception {
        bo = new ByteArrayOutputStream();
        w(10); ws(""); tagInt("i", 1); w(0);
        byte[] gz = gzip(bo.toByteArray());
        byte[] raw = NbtReader.gunzip(gz);
        byte[] cut = new byte[raw.length - 2];
        System.arraycopy(raw, 0, cut, 0, cut.length);
        byte[] gz2;
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        GZIPOutputStream g = new GZIPOutputStream(o);
        g.write(cut);
        g.close();
        gz2 = o.toByteArray();
        boolean threw = false;
        try {
            NbtReader.readGz(gz2);
        } catch (IOException e) {
            threw = true;
        }
        ok(threw, "truncated NBT -> IOException (consumed discipline)");
    }

    void testIndexFormulas() {
        ok(ChunkExport.blockIndex(0, 0, 0) == 0, "idx(0,0,0)");
        ok(ChunkExport.blockIndex(1, 0, 0) == 2048, "idx x=1<<11");
        ok(ChunkExport.blockIndex(0, 1, 0) == 1, "idx y innermost");
        ok(ChunkExport.blockIndex(0, 0, 1) == 128, "idx z<<7");
        ok(ChunkExport.blockIndex(15, 127, 15) == 32767, "idx max");
        byte[] a = new byte[ChunkExport.NIBBLE_LEN];
        a[0] = 0x31; // low=1 (idx0), high=3 (idx1)
        ok(ChunkExport.nibble(a, 0) == 1, "nibble even=low");
        ok(ChunkExport.nibble(a, 1) == 3, "nibble odd=high");
        // roundtrip: every idx maps to distinct nibble slot
        int distinct = 0;
        for (int i = 0; i < 64; i++) {
            if (ChunkExport.nibble(a, i) != ChunkExport.nibble(a, (i + 1) % 64)) { distinct++; }
        }
        ok(distinct > 0, "nibble spread");
    }

    void testRle() {
        ok("".equals(ChunkExport.rle(new int[0])), "rle empty");
        ok("1:3|2:1|0:2".equals(ChunkExport.rle(new int[]{1, 1, 1, 2, 0, 0})), "rle runs");
        ok("5:1".equals(ChunkExport.rle(new int[]{5})), "rle single");
        // decode roundtrip
        int[] vals = new int[]{0, 0, 3, 3, 3, 0};
        String enc = ChunkExport.rle(vals);
        String[] runs = enc.split("\\|");
        java.util.List<Integer> dec = new java.util.ArrayList<Integer>();
        for (String r : runs) {
            String[] p = r.split(":");
            int v = Integer.parseInt(p[0]);
            int n = Integer.parseInt(p[1]);
            for (int i = 0; i < n; i++) { dec.add(v); }
        }
        ok(dec.size() == vals.length && dec.get(2) == 3 && dec.get(5) == 0, "rle decode roundtrip");
    }

    void testB36Path() {
        // 0327 字节码锤（§38/L-45）：目录=b36(x&63)/b36(z&63)，文件名=全 b36。
        File f = ChunkExport.chunkFile(new File("/w"), 10, -28);
        ok(f.getPath().replace('\\', '/').endsWith("/w/a/10/c.a.-s.dat"), "b36 mask path: " + f);
        File f0 = ChunkExport.chunkFile(new File("/w"), 0, 0);
        ok(f0.getPath().replace('\\', '/').endsWith("/w/0/0/c.0.0.dat"), "b36 zero path");
        File f64 = ChunkExport.chunkFile(new File("/w"), 64, 67);
        ok(f64.getPath().replace('\\', '/').endsWith("/w/0/3/c.1s.1v.dat"), "b36 wrap>=32: " + f64);
    }

    void testPresentFalse() throws Exception {
        File tmp = File.createTempFile("mcastor", ".dir");
        ok(true, "tmp placeholder");
        tmp.delete();
        String j = ChunkExport.export(tmp, 999, 999);
        ok(j.contains("\"present\":false") && j.startsWith("{\"x\":999,\"z\":999"), "absent -> present:false: " + j);
    }

    void testFullChunkExport() throws Exception {
        // build a synthetic chunk .dat: all air except block at (1,64,2)=4, meta nibble=2, TE Furnace
        bo = new ByteArrayOutputStream();
        w(10); ws("");
        w(10); ws("Level");
        byte[] blocks = new byte[ChunkExport.BLOCKS_LEN];
        blocks[ChunkExport.blockIndex(1, 64, 2)] = 4;
        byte[] data = new byte[ChunkExport.NIBBLE_LEN];
        int idx = ChunkExport.blockIndex(1, 64, 2);
        // nibble convention: even idx=low, odd=high — write value 2 at correct half
        if ((idx & 1) == 0) {
            data[idx >> 1] = (byte) (data[idx >> 1] & 0xF0 | 2);
        } else {
            data[idx >> 1] = (byte) (data[idx >> 1] & 0x0F | (2 << 4));
        }
        byte[] sky = new byte[ChunkExport.NIBBLE_LEN];
        byte[] bl = new byte[ChunkExport.NIBBLE_LEN];
        byte[] hm = new byte[256];
        hm[0] = 70;
        tagInt("xPos", 3);
        tagInt("zPos", -4);
        tagLong("LastUpdate", 12345L);
        tagByte("TerrainGenerated", (byte) 1);
        tagBytes("Blocks", blocks);
        tagBytes("Data", data);
        tagBytes("SkyLight", sky);
        tagBytes("BlockLight", bl);
        tagBytes("HeightMap", hm);
        // TileEntities: list<compound> Furnace with Items (elements: no type/name prefix)
        w(9); ws("TileEntities"); w(10); w32(1);
        tagStr("id", "Furnace");
        tagInt("x", 9); tagInt("y", 65); tagInt("z", 13);
        tagShort("BurnTime", (short) 100); tagShort("CookTime", (short) 50);
        w(9); ws("Items"); w(10); w32(2);
        tagByte("Slot", (byte) 0); tagShort("id", (short) 15); tagByte("Count", (byte) 1); tagShort("Damage", (short) 0); w(0);
        tagByte("Slot", (byte) 2); tagShort("id", (short) 265); tagByte("Count", (byte) 1); tagShort("Damage", (short) 0); w(0);
        w(0); // end TE compound
        w(0); // end Level
        w(0); // end root
        byte[] gz = gzip(bo.toByteArray());
        File dir = new File(System.getProperty("java.io.tmpdir"), "mcastor_chunk/a/10");
        dir.mkdirs();
        File dat = new File(dir, "c.a.-s.dat");
        java.nio.file.Files.write(dat.toPath(), gz);
        String json = ChunkExport.export(new File(System.getProperty("java.io.tmpdir"), "mcastor_chunk"), 10, -28);
        ok(json.contains("\"present\":true"), "export present");
        ok(json.contains("\"xPos\":3"), "xPos");
        ok(json.contains("\"lastUpdate\":12345"), "lastUpdate");
        ok(json.contains("\"terrainGenerated\":true"), "terrainGenerated");
        // blocks RLE: 0-run up to idx, then 4:1
        String blocksRle = json.substring(json.indexOf("\"blocks\":\"") + 10, json.indexOf("\",\"data\""));
        // decode: total counts must = 32768, one run of 4 length 1
        int total = 0; boolean has4 = false;
        for (String r : blocksRle.split("\\|")) {
            String[] p = r.split(":");
            total += Integer.parseInt(p[1]);
            if (p[0].equals("4") && p[1].equals("1")) has4 = true;
        }
        ok(total == ChunkExport.BLOCKS_LEN && has4, "blocks RLE total+id4");
        ok(json.contains("\"data\":\""), "data key");
        // data decode: value 2 at idx
        String dataRle = json.substring(json.indexOf("\"data\":\"") + 8, json.indexOf("\",\"skyLight\""));
        int di = 0; boolean meta2 = false;
        for (String r : dataRle.split("\\|")) {
            String[] p = r.split(":");
            int v = Integer.parseInt(p[0]);
            int n = Integer.parseInt(p[1]);
            if (v == 2 && di <= idx && idx < di + n) meta2 = true;
            di += n;
        }
        ok(meta2, "nibble meta=2 roundtrip at blockIndex");
        ok(json.contains("\"id\":\"Furnace\""), "TE id");
        ok(json.contains("\"burn\"") || json.contains("\"BurnTime\":100"), "TE BurnTime passthrough");
        ok(json.contains("\"items\":[{\"slot\":0,\"id\":15,\"count\":1,\"dmg\":0},{\"slot\":2,\"id\":265,\"count\":1,\"dmg\":0}]"), "TE items exact: " + json.substring(json.indexOf("\"items\"")));
        ok(json.contains("\"heightMap\":[70,"), "heightMap first");
        dat.delete(); dat.getParentFile().delete();
    }

    // ---- D7 NbtWriter 段（生产写入器：往返纪律+响亮拒绝+真盘 level.dat） ----

    /** 深相等：树模型=LinkedHashMap/ArrayList/标装箱/byte[]/int[]，逐型递归。 */
    static boolean deepEquals(Object a, Object b) {
        if (a == null || b == null) {
            return a == b;
        }
        if (a instanceof Map && b instanceof Map) {
            Map<?, ?> ma = (Map<?, ?>) a;
            Map<?, ?> mb = (Map<?, ?>) b;
            if (ma.size() != mb.size()) {
                return false;
            }
            for (Map.Entry<?, ?> e : ma.entrySet()) {
                if (!mb.containsKey(e.getKey()) || !deepEquals(e.getValue(), mb.get(e.getKey()))) {
                    return false;
                }
            }
            return true;
        }
        if (a instanceof List && b instanceof List) {
            List<?> la = (List<?>) a;
            List<?> lb = (List<?>) b;
            if (la.size() != lb.size()) {
                return false;
            }
            for (int i = 0; i < la.size(); i++) {
                if (!deepEquals(la.get(i), lb.get(i))) {
                    return false;
                }
            }
            return true;
        }
        if (a instanceof byte[]) {
            return b instanceof byte[] && java.util.Arrays.equals((byte[]) a, (byte[]) b);
        }
        if (a instanceof int[]) {
            return b instanceof int[] && java.util.Arrays.equals((int[]) a, (int[]) b);
        }
        return a.getClass() == b.getClass() && a.equals(b);
    }

    void testWriterRoundtrip() throws Exception {
        LinkedHashMap<String, Object> root = new LinkedHashMap<String, Object>();
        root.put("b", (byte) -7);
        root.put("s", (short) 300);
        root.put("i", 70000);
        root.put("l", 5000000000L);
        root.put("f", 1.5f);
        root.put("d", 2.25);
        root.put("ba", new byte[]{1, 2, 3});
        root.put("st", "hello 中文");
        root.put("ia", new int[]{5, -5});
        LinkedHashMap<String, Object> sub = new LinkedHashMap<String, Object>();
        sub.put("k", 1);
        LinkedHashMap<String, Object> sub2 = new LinkedHashMap<String, Object>();
        sub2.put("k", 2);
        java.util.List<Object> li = new java.util.ArrayList<Object>();
        li.add(sub);
        li.add(sub2);
        root.put("li", li);
        java.util.List<Object> ints = new java.util.ArrayList<Object>();
        ints.add(10);
        ints.add(20);
        root.put("ints", ints);
        root.put("empty", new java.util.ArrayList<Object>());
        byte[] gz = NbtWriter.writeGz("", root);
        Map<String, Object> back = NbtReader.readGz(gz);
        ok(deepEquals(root, back), "NbtWriter full-12-tag tree roundtrip");
        // 未压缩形态同样可被 readRaw 全消费（完整性纪律=reader 内置）
        Map<String, Object> back2 = NbtReader.readRaw(NbtWriter.writeRaw("root", root));
        ok(deepEquals(root, back2), "writeRaw/readRaw roundtrip with named root");
    }

    void testWriterLoudRejects() {
        LinkedHashMap<String, Object> r1 = new LinkedHashMap<String, Object>();
        java.util.List<Object> mixed = new java.util.ArrayList<Object>();
        mixed.add(1);
        mixed.add("x");
        r1.put("bad", mixed);
        boolean threw = false;
        try {
            NbtWriter.writeRaw("", r1);
        } catch (IOException e) {
            threw = true;
        }
        ok(threw, "heterogeneous list -> IOException");
        LinkedHashMap<String, Object> r2 = new LinkedHashMap<String, Object>();
        r2.put("nul", null);
        threw = false;
        try {
            NbtWriter.writeRaw("", r2);
        } catch (IOException e) {
            threw = true;
        }
        ok(threw, "null value -> IOException");
        LinkedHashMap<String, Object> r3 = new LinkedHashMap<String, Object>();
        r3.put("bool", Boolean.TRUE);
        threw = false;
        try {
            NbtWriter.writeRaw("", r3);
        } catch (IOException e) {
            threw = true;
        }
        ok(threw, "unknown type (Boolean) -> IOException");
    }

    void testWriterRealLevelDat() throws Exception {
        // 真盘样本：attic（Classic/Infdev 代）+ betacraft（Beta 代）各一，存在才验，缺=记 skip 绿
        String[] paths = {
                System.getProperty("user.home") + "\\AppData\\Roaming\\.attic\\default instance\\saves\\W173\\level.dat",
                System.getProperty("user.home") + "\\AppData\\Roaming\\.betacraft\\default instance\\saves\\New World\\level.dat",
        };
        int tested = 0;
        for (String p : paths) {
            File f = new File(p);
            if (!f.isFile()) {
                ok(true, "real level.dat absent, skip: " + f.getName());
                continue;
            }
            byte[] gz = java.nio.file.Files.readAllBytes(f.toPath());
            Map<String, Object> t1 = NbtReader.readGz(gz);
            byte[] rewritten = NbtWriter.writeGz("", t1);
            Map<String, Object> t2 = NbtReader.readGz(rewritten);
            ok(deepEquals(t1, t2), "real level.dat read->write->read structure-equal: " + p);
            tested++;
        }
        ok(tested >= 1, "at least one real level.dat tested (found=" + tested + ")");
    }

    void testRegionWriterRoundtrip() throws Exception {
        // T4 mcr 写侧（无头窗 2026-11-26）：夹具目录=%TEMP%，绝不触碰游戏目录。
        File dir = new File(System.getProperty("java.io.tmpdir"),
                "mcaut\\regionw-" + System.currentTimeMillis());
        File region = new File(dir, "region");
        region.mkdirs();
        // 1) 首写 (2,3)：新文件 8192 头 + 单位从 2 起
        java.util.Map<String, Object> lv = new java.util.LinkedHashMap<String, Object>();
        lv.put("xPos", Integer.valueOf(2));
        lv.put("zPos", Integer.valueOf(3));
        lv.put("Blocks", new byte[2048]);
        lv.put("b", "v1");
        java.util.Map<String, Object> root = new java.util.LinkedHashMap<String, Object>();
        root.put("Level", lv);
        RegionStore.writeChunk(dir, 2, 3, root);
        File rf = new File(region, "r.0.0.mcr");
        ok(rf.isFile(), "region file created: " + rf.getName());
        ok(rf.length() == 8192L + 4096L, "file=8192 头 + 1 单位 实=" + rf.length());
        java.io.RandomAccessFile raf = new java.io.RandomAccessFile(rf, "r");
        raf.seek((2 + 3 * 32) * 4L);
        int entry = raf.readInt();
        ok(entry == ((2 << 8) | 1), "定位表=unit2|1unit 实=" + Integer.toHexString(entry));
        raf.seek(4096 + (2 + 3 * 32) * 4L);
        int ts = raf.readInt();
        ok(ts > 1700000000, "时间表 slot 写当前秒 实=" + ts);
        raf.close();
        Map<String, Object> back = RegionStore.readChunk(dir, 2, 3);
        ok(back != null && deepEquals(root, back), "写读往返结构相等 (2,3)");
        // 2) 覆盖写同坐标：原地复用同单位，文件零增长
        lv.put("b", "v2");
        RegionStore.writeChunk(dir, 2, 3, root);
        ok(rf.length() == 8192L + 4096L, "覆盖写复用单位零增长 实=" + rf.length());
        Map<String, Object> back2 = RegionStore.readChunk(dir, 2, 3);
        ok("v2".equals(((Map<?, ?>) back2.get("Level")).get("b")), "覆盖写读回 v2");
        // 3) 负坐标路径：(−33,−5)→r.−2.−1
        File dir2 = new File(System.getProperty("java.io.tmpdir"),
                "mcaut\\regionw-neg-" + System.currentTimeMillis());
        RegionStore.writeChunk(dir2, -33, -5, root);
        ok(new File(dir2, "region\\r.-2.-1.mcr").isFile(), "负坐标路径 r.-2.-1.mcr");
        ok(deepEquals(root, RegionStore.readChunk(dir2, -33, -5)), "负坐标往返");
        // 4) 超容量响亮拒绝：16KB **真随机**（图案数据可压=首版陷阱，实锤在案）
        byte[] big = new byte[16384];
        new java.util.Random(42L).nextBytes(big);
        lv.put("Blocks", big);
        boolean rejected = false;
        try {
            RegionStore.writeChunk(dir, 5, 5, root);
        } catch (java.io.IOException e) {
            rejected = e.getMessage().contains("4092");
        }
        ok(rejected, "超 4092 容量 IOException 响亮（不截断）");
        lv.put("Blocks", new byte[2048]);
        // 5) null root 拒
        boolean nullRej = false;
        try {
            RegionStore.writeChunk(dir, 6, 6, null);
        } catch (java.io.IOException e) {
            nullRej = true;
        }
        ok(nullRej, "null root IOException 响亮");
        // 6) 同区多 chunk 追加：(2,3) 已占 unit2，(3,4) 应落 unit3
        RegionStore.writeChunk(dir, 3, 4, root);
        raf = new java.io.RandomAccessFile(rf, "r");
        raf.seek((3 + 4 * 32) * 4L);
        entry = raf.readInt();
        raf.close();
        ok(entry >>> 8 == 3, "(3,4) 追加 unit3 实=" + (entry >>> 8));
        ok(deepEquals(root, RegionStore.readChunk(dir, 3, 4)), "(3,4) 往返");
        ok(rf.length() == 8192L + 4096L * 2, "两 chunk 两单位 实=" + rf.length());
        // 清理（仅夹具目录）
        deleteTree(dir);
        deleteTree(dir2);
    }

    private static void deleteTree(File f) {
        if (f.isDirectory()) {
            File[] cs = f.listFiles();
            if (cs != null) {
                for (File c : cs) {
                    deleteTree(c);
                }
            }
        }
        f.delete();
    }

    // ---- [L-46] SaveAssemble 组装→ChunkExport 读回往返（era 六件外挂 save 腿，账本 §39） ----

    void testSaveAssembleRoundtrip() throws Exception {
        File dir = new File(System.getProperty("java.io.tmpdir"),
                "mcaut\\saveasm-" + System.currentTimeMillis());
        // 合成 saveexport detail（0313+ 全数组腿）：blocks 全零+(1,64,2)=4、data nibble 2、
        // sky nibble 5、block nibble 3、heightMap[0]=70；坐标走 mask 目录腿 (10,−28)。
        int idx = ChunkExport.blockIndex(1, 64, 2);
        String blocksRle = "0:" + idx + "|4:1|0:" + (ChunkExport.BLOCKS_LEN - idx - 1);
        String dataRle = "0:" + idx + "|2:1|0:" + (ChunkExport.BLOCKS_LEN - idx - 1);
        String skyRle = "0:5|5:1|0:" + (ChunkExport.BLOCKS_LEN - 6);
        String blRle = "3:1|0:" + (ChunkExport.BLOCKS_LEN - 1);
        StringBuilder hm = new StringBuilder();
        for (int i = 0; i < 256; i++) {
            if (i > 0) {
                hm.append(',');
            }
            hm.append(i == 0 ? 70 : 12);
        }
        String export = "{\"versionId\":\"inf-20100313\",\"time\":777,\"spawnX\":8,\"spawnY\":64,"
                + "\"spawnZ\":8,\"chunks\":[{\"x\":10,\"z\":-28,\"blocks\":\"" + blocksRle
                + "\",\"data\":\"" + dataRle + "\",\"skyLight\":\"" + skyRle + "\",\"blockLight\":\""
                + blRle + "\",\"heightMap\":[" + hm + "]}],\"loaded\":1,"
                + "\"streams\":[1152921504606846976,-9223372036854775808,20261201],"
                + "\"streamOrigin\":\"net.minecraft.a.a.c.a.a\","
                + "\"playerX\":8.5,\"playerY\":64.25,\"playerZ\":-3.75,\"dirtyMissing\":[]}";
        int n = SaveAssemble.assemble(dir, SaveAssemble.parse(export), 12345L);
        ok(n == 1, "assemble chunks=1");
        ok(new File(dir, "level.dat").isFile(), "level.dat written");
        ok(new File(dir, "a/10/c.a.-s.dat").isFile(), "chunk mask path a/10/c.a.-s.dat");
        // level.dat 对榫（§38 键集+Player 可缺）
        Map<String, Object> lvl = (Map<String, Object>) NbtReader.readGz(
                java.nio.file.Files.readAllBytes(new File(dir, "level.dat").toPath()));
        Map<?, ?> d = (Map<?, ?>) lvl.get("Data");
        ok(d != null && ((Long) d.get("RandomSeed")) == 12345L, "RandomSeed=seed");
        ok(((Integer) d.get("SpawnX")) == 8 && ((Integer) d.get("SpawnY")) == 64
                && ((Integer) d.get("SpawnZ")) == 8, "spawn I 三件");
        ok(((Long) d.get("Time")) == 777L, "Time=export time");
        ok(((Long) d.get("SizeOnDisk")) == 0L, "SizeOnDisk=0");
        ok(((Long) d.get("LastPlayed")) > 0L, "LastPlayed>0");
        // [L-48b] MCA 扩展段往返（§39⑩：Origin(S)/Mode(S=captured)/Streams(List<Long>)）
        Map<?, ?> mca = (Map<?, ?>) d.get("MCA");
        ok(mca != null && "net.minecraft.a.a.c.a.a".equals(mca.get("Origin"))
                && "captured".equals(mca.get("Mode")), "MCA Origin/Mode");
        List<?> st = (List<?>) mca.get("Streams");
        ok(st != null && st.size() == 3 && st.get(0) instanceof Long
                && ((Long) st.get(0)) == 1152921504606846976L
                && ((Long) st.get(1)) == Long.MIN_VALUE
                && ((Long) st.get(2)) == 20261201L, "MCA Streams List<Long> 极值往返");
        // [L-48f] 代际键 Version（GUI ours 判别源；Origin=噪声来源不再误比=存盘自锁案）
        ok("inf-20100313".equals(mca.get("Version")), "MCA Version=export versionId");
        // [L-48g] 玩家坐标腿：export 带 playerX/Y/Z → MCA.PlayerPos=List<Double>
        // [x,y,z] 往返对榫（NbtWriter tagOf(Double)=6 首元素推导，同 synthPlayer.Pos 形制）
        List<?> pp = (List<?>) mca.get("PlayerPos");
        ok(pp != null && pp.size() == 3 && pp.get(0) instanceof Double
                && ((Double) pp.get(0)) == 8.5 && ((Double) pp.get(1)) == 64.25
                && ((Double) pp.get(2)) == -3.75, "MCA PlayerPos=List<Double> 往返");
        // [L-46 勘误] Player 必写腿（读侧缺=进界 IOOBE，活体实锤）：13 键+Pos/Motion/Rotation 形制
        Map<?, ?> pl = (Map<?, ?>) d.get("Player");
        ok(pl != null && pl.size() == 13 && "LocalPlayer".equals(pl.get("id")), "Player 13 键 id");
        ok(((List<?>) pl.get("Pos")).size() == 3 && ((List<?>) pl.get("Pos")).get(0) instanceof Double
                && ((List<?>) pl.get("Motion")).get(0) instanceof Double
                && ((List<?>) pl.get("Rotation")).get(0) instanceof Float, "Pos/Motion/Rotation 型（Pos=Double 活体 CCE 锤）");
        ok(((Short) pl.get("Health")) == 20 && ((List<?>) pl.get("Inventory")).isEmpty(), "Health/Inventory");
        // ChunkExport 读回：编码同形⇒RLE 串逐键全等
        String back = ChunkExport.export(dir, 10, -28);
        ok(back.contains("\"present\":true"), "readback present");
        ok(back.contains("\"xPos\":10") && back.contains("\"zPos\":-28"), "readback coords");
        ok(back.contains("\"lastUpdate\":777"), "readback LastUpdate");
        ok(back.contains("\"terrainGenerated\":null"), "零附加键（无 TerrainGenerated）");
        ok(back.substring(back.indexOf("\"blocks\":\"") + 10, back.indexOf("\",\"data\""))
                .equals(blocksRle), "blocks RLE 往返全等");
        ok(back.substring(back.indexOf("\"data\":\"") + 8, back.indexOf("\",\"skyLight\""))
                .equals(dataRle), "data nibble 往返全等");
        ok(back.substring(back.indexOf("\"skyLight\":\"") + 12, back.indexOf("\",\"blockLight\""))
                .equals(skyRle), "skyLight 往返全等");
        ok(back.substring(back.indexOf("\"blockLight\":\"") + 14, back.indexOf("\",\"heightMap\""))
                .equals(blRle), "blockLight 往返全等");
        ok(back.contains("\"heightMap\":[" + hm + "]"), "heightMap 往返全等");
        ok(back.contains("\"tileEntities\":[]"), "TileEntities 空表");
        // 0227 腿：export 无四键 → 散件写 xPos/zPos/LastUpdate/Blocks 四键
        // +Entities/TileEntities 空占位六键（[L-48k] 判决②：0415 键形留位不写值——
        // EntityMap 属 Indev 遗留非 0316+ 语义，实体值腿整体移交工程二）。
        // 余键省略=0327 读侧 isEmpty/ifnull 兜底再生成（§39），勿写垃圾值。
        File dir2 = new File(System.getProperty("java.io.tmpdir"),
                "mcaut\\saveasm227-" + System.currentTimeMillis());
        String export227 = "{\"versionId\":\"inf-20100227\",\"time\":42,\"spawnX\":0,\"spawnY\":64,"
                + "\"spawnZ\":0,\"chunks\":[{\"x\":1,\"z\":2,\"blocks\":\"0:" + ChunkExport.BLOCKS_LEN
                + "\"}],\"loaded\":1,\"dirtyMissing\":[]}";
        SaveAssemble.assemble(dir2, SaveAssemble.parse(export227), 7L);
        Map<String, Object> root227 = NbtReader.readGz(java.nio.file.Files.readAllBytes(
                new File(dir2, "1/2/c.1.2.dat").toPath()));
        Map<?, ?> lv227 = (Map<?, ?>) root227.get("Level");
        ok(lv227 != null && lv227.size() == 6 && lv227.containsKey("Blocks")
                && lv227.containsKey("xPos") && lv227.containsKey("zPos")
                && lv227.containsKey("LastUpdate")
                && !lv227.containsKey("Data") && !lv227.containsKey("SkyLight")
                && !lv227.containsKey("BlockLight") && !lv227.containsKey("HeightMap"),
                "0227 四键+占位六键模板");
        ok(lv227.get("Entities") instanceof List && ((List<?>) lv227.get("Entities")).isEmpty()
                && lv227.get("TileEntities") instanceof List
                && ((List<?>) lv227.get("TileEntities")).isEmpty(),
                "0227 空 Entities+TileEntities 键位占位（判决②）");
        // [L-48b] 负腿：export 无 streams → level.dat 不写 MCA（L-46/47 组装件零变化）
        Map<String, Object> lvl227 = (Map<String, Object>) NbtReader.readGz(
                java.nio.file.Files.readAllBytes(new File(dir2, "level.dat").toPath()));
        Map<?, ?> d227 = (Map<?, ?>) lvl227.get("Data");
        ok(d227 != null && !d227.containsKey("MCA"), "无 streams=不写 MCA");
        // [L-48g] 玩家坐标独立腿：无 streams 但带 playerX/Y/Z（0227 形制）→ MCA 单写
        // PlayerPos+Version（ours 判别键，L-48f 自锁案纪律），无 Origin/Mode/Streams
        File dir3 = new File(System.getProperty("java.io.tmpdir"),
                "mcaut\\saveasmp-" + System.currentTimeMillis());
        SaveAssemble.assemble(dir3, SaveAssemble.parse(
                "{\"versionId\":\"inf-20100227\",\"time\":9,\"spawnX\":0,\"spawnY\":64,"
                        + "\"spawnZ\":0,\"chunks\":[],\"loaded\":0,"
                        + "\"playerX\":1.5,\"playerY\":70.0,\"playerZ\":-2.25}"), 3L);
        Map<String, Object> lvl3 = (Map<String, Object>) NbtReader.readGz(
                java.nio.file.Files.readAllBytes(new File(dir3, "level.dat").toPath()));
        Map<?, ?> mca3 = (Map<?, ?>) ((Map<?, ?>) lvl3.get("Data")).get("MCA");
        List<?> pp3 = mca3 == null ? null : (List<?>) mca3.get("PlayerPos");
        ok(mca3 != null && pp3 != null && pp3.size() == 3
                && ((Double) pp3.get(0)) == 1.5 && ((Double) pp3.get(1)) == 70.0
                && ((Double) pp3.get(2)) == -2.25, "player-only MCA PlayerPos 独立写");
        ok("inf-20100227".equals(mca3.get("Version")) && !mca3.containsKey("Streams")
                && !mca3.containsKey("Mode") && !mca3.containsKey("Origin"),
                "player-only MCA 结构（Version 在、噪声键无）");
        // 响亮拒绝腿：seed 缺=CLI 闸；rle 总长不符=IOException
        boolean threw = false;
        try {
            SaveAssemble.assemble(new File(dir2, "x"),
                    SaveAssemble.parse("{\"time\":0,\"spawnX\":0,\"spawnY\":0,\"spawnZ\":0,"
                            + "\"chunks\":[{\"x\":0,\"z\":0,\"blocks\":\"0:10\"}]}"), 1L);
        } catch (IOException e) {
            threw = true;
        }
        ok(threw, "rle 总长 10≠32768 响亮拒");
        deleteTree(dir);
        deleteTree(dir2);
        deleteTree(dir3);
    }

    // ---- [L-48k] 实体分桶/Player 捕获覆盖（账本 §50，判决①②③写侧腿） ----

    void testSaveAssembleEntities() throws Exception {
        File dir = new File(System.getProperty("java.io.tmpdir"),
                "mcaut\\saveasme-" + System.currentTimeMillis());
        int idx = ChunkExport.blockIndex(1, 64, 2);
        String blocksRle = "0:" + idx + "|4:1|0:" + (ChunkExport.BLOCKS_LEN - idx - 1);
        // chunk (10, 268435428=游戏约定 -448>>>4) 覆盖 x∈[160,176) z∈[−448,−432)；
        // Sheep 落 (0,0) 未导出件=丢弃计数
        String export = "{\"versionId\":\"inf-20100316\",\"time\":500,\"spawnX\":8,\"spawnY\":64,"
                + "\"spawnZ\":8,\"chunks\":[{\"x\":10,\"z\":268435428,\"blocks\":\"" + blocksRle
                + "\"}],\"loaded\":1,"
                + "\"entities\":["
                + "{\"kind\":\"Pig\",\"x\":165.5,\"y\":64.25,\"z\":-440.5,\"mx\":0.1,\"my\":-0.2,"
                + "\"mz\":0.3,\"yaw\":90.5,\"pitch\":-12.25,\"health\":10},"
                + "{\"kind\":\"PrimedTnt\",\"x\":161.0,\"y\":65.0,\"z\":-447.0,\"mx\":0.0,\"my\":0.0,"
                + "\"mz\":0.0,\"yaw\":0.0,\"pitch\":0.0},"
                + "{\"kind\":\"Sheep\",\"x\":5.5,\"y\":70.0,\"z\":5.5,\"mx\":0.0,\"my\":0.0,"
                + "\"mz\":0.0,\"yaw\":0.0,\"pitch\":0.0,\"health\":8}],"
                + "\"playerX\":165.5,\"playerY\":64.25,\"playerZ\":-440.5,"
                + "\"playerMotX\":0.5,\"playerMotY\":-0.75,\"playerMotZ\":1.25,"
                + "\"playerYaw\":123.5,\"playerPitch\":-45.25,\"playerHealth\":16,"
                + "\"dirtyMissing\":[]}";
        SaveAssemble.assemble(dir, SaveAssemble.parse(export), 9L);
        Map<String, Object> root = NbtReader.readGz(java.nio.file.Files.readAllBytes(
                ChunkExport.chunkFile(dir, 10, 268435428).toPath()));
        Map<?, ?> lv = (Map<?, ?>) root.get("Level");
        // ① Entities 分桶（0415 键形）：pig(living 11 键)+tnt(非 living 7 键)入桶，
        // Sheep 件不在导出=stdout 丢弃计数，不落盘
        List<?> ents = (List<?>) lv.get("Entities");
        ok(ents != null && ents.size() == 2, "Entities 分桶=2（丢弃腿不落盘）");
        Map<?, ?> pig = (Map<?, ?>) ents.get(0);
        ok("Pig".equals(pig.get("id")), "pig id 串");
        List<?> pos = (List<?>) pig.get("Pos");
        ok(pos.size() == 3 && pos.get(0) instanceof Double
                && ((Double) pos.get(0)) == 165.5 && ((Double) pos.get(2)) == -440.5,
                "Pos=List<Double> 键形");
        List<?> mot = (List<?>) pig.get("Motion");
        ok(mot.get(0) instanceof Double && ((Double) mot.get(0)) == 0.1
                && ((Double) mot.get(2)) == 0.3, "Motion=List<Double>");
        List<?> rot = (List<?>) pig.get("Rotation");
        ok(rot.get(0) instanceof Float && ((Float) rot.get(0)) == 90.5f
                && ((Float) rot.get(1)) == -12.25f, "Rotation=List<Float>");
        ok(pig.get("FallDistance") instanceof Float && ((Float) pig.get("FallDistance")) == 0f
                && pig.get("Fire") instanceof Short && ((Short) pig.get("Fire")) == 0
                && ((Short) pig.get("Air")) == 300, "FallDistance/Fire/Air 键形");
        ok(pig.get("Health") instanceof Short && ((Short) pig.get("Health")) == 10
                && ((Short) pig.get("HurtTime")) == 0 && ((Short) pig.get("DeathTime")) == 0
                && ((Short) pig.get("AttackTime")) == 0, "living 增量 Health 四键");
        Map<?, ?> tnt = (Map<?, ?>) ents.get(1);
        ok(!tnt.containsKey("Health") && !tnt.containsKey("HurtTime")
                && !tnt.containsKey("DeathTime") && !tnt.containsKey("AttackTime"),
                "非 living（tnt）无 Health 四键");
        ok(lv.get("TileEntities") instanceof List && ((List<?>) lv.get("TileEntities")).isEmpty(),
                "full 件 TileEntities 空表（键序 Entities 后）");
        // ③ Player 捕获覆盖（判决①）：13 键形制不变，Motion/Rotation/Health=捕获值
        Map<String, Object> lvl = (Map<String, Object>) NbtReader.readGz(
                java.nio.file.Files.readAllBytes(new File(dir, "level.dat").toPath()));
        Map<?, ?> pl = (Map<?, ?>) ((Map<?, ?>) lvl.get("Data")).get("Player");
        ok(pl.size() == 13 && "LocalPlayer".equals(pl.get("id")), "Player 13 键（覆盖不加键）");
        List<?> ppos = (List<?>) pl.get("Pos");
        ok(((Double) ppos.get(0)) == 165.5 && ((Double) ppos.get(1)) == 64.25,
                "Pos=playerX/Y 捕获值");
        List<?> pmot = (List<?>) pl.get("Motion");
        ok(((Double) pmot.get(0)) == 0.5 && ((Double) pmot.get(1)) == -0.75
                && ((Double) pmot.get(2)) == 1.25, "Motion=playerMot* 覆盖");
        List<?> prot = (List<?>) pl.get("Rotation");
        ok(prot.get(0) instanceof Float && ((Float) prot.get(0)) == 123.5f
                && ((Float) prot.get(1)) == -45.25f, "Rotation=playerYaw/Pitch 覆盖（Float 形制）");
        ok(pl.get("Health") instanceof Short && ((Short) pl.get("Health")) == 16,
                "Health=playerHealth 覆盖");
        // 响亮拒腿：entities 元素缺 kind / playerMot 半套=IOException
        boolean threw = false;
        try {
            SaveAssemble.assemble(new File(dir, "x"), SaveAssemble.parse(
                    "{\"time\":0,\"spawnX\":0,\"spawnY\":64,\"spawnZ\":0,\"chunks\":[],"
                            + "\"entities\":[{\"x\":1.0,\"y\":2.0,\"z\":3.0,\"mx\":0.0,\"my\":0.0,"
                            + "\"mz\":0.0,\"yaw\":0.0,\"pitch\":0.0}]}"), 1L);
        } catch (java.io.IOException e) {
            threw = true;
        }
        ok(threw, "entities 元素缺 kind 响亮拒");
        threw = false;
        try {
            SaveAssemble.assemble(new File(dir, "y"), SaveAssemble.parse(
                    "{\"time\":0,\"spawnX\":0,\"spawnY\":64,\"spawnZ\":0,\"chunks\":[],"
                            + "\"playerMotX\":0.5}"), 1L);
        } catch (java.io.IOException e) {
            threw = true;
        }
        ok(threw, "playerMot 半套响亮拒");
        // [L-62] 物品栏/掉落物写侧腿（账本 §62，活体"物品栏未存/掉落物未存"）：
        // playerInv→Inventory 0415 键形（Slot/id/Count/Damage）+playerInvCur→
        // SelectedItem（14 键）；entities kind=Item 件→Item{id,Count,Damage} 子件。
        File dir4 = new File(dir, "inv");
        String export4 = "{\"versionId\":\"inf-20100316\",\"time\":1,\"spawnX\":8,\"spawnY\":64,"
                + "\"spawnZ\":8,\"chunks\":[{\"x\":10,\"z\":268435428,\"blocks\":\"" + blocksRle
                + "\"}],\"loaded\":1,"
                + "\"entities\":[{\"kind\":\"Item\",\"x\":165.5,\"y\":64.25,\"z\":-440.5,"
                + "\"mx\":0.0,\"my\":0.1,\"mz\":0.0,\"yaw\":0.0,\"pitch\":0.0,"
                + "\"item\":{\"id\":4,\"count\":12,\"dmg\":0}}],"
                + "\"playerInv\":[{\"s\":0,\"id\":1,\"count\":64,\"dmg\":0},"
                + "{\"s\":3,\"id\":16,\"count\":1,\"dmg\":3},{\"s\":100,\"id\":298,\"count\":1,\"dmg\":0}],"
                + "\"playerInvCur\":3,\"dirtyMissing\":[]}";
        SaveAssemble.assemble(dir4, SaveAssemble.parse(export4), 9L);
        Map<String, Object> lvl4 = (Map<String, Object>) NbtReader.readGz(
                java.nio.file.Files.readAllBytes(new File(dir4, "level.dat").toPath()));
        Map<?, ?> pl4 = (Map<?, ?>) ((Map<?, ?>) lvl4.get("Data")).get("Player");
        ok(pl4.size() == 14, "Player 14 键（+SelectedItem）");
        ok(pl4.get("SelectedItem") instanceof Integer
                && ((Integer) pl4.get("SelectedItem")) == 3, "SelectedItem=playerInvCur");
        List<?> inv4 = (List<?>) pl4.get("Inventory");
        ok(inv4 != null && inv4.size() == 3, "Inventory=playerInv 三件");
        Map<?, ?> is0 = (Map<?, ?>) inv4.get(0);
        ok(is0.get("Slot") instanceof Byte && ((Byte) is0.get("Slot")) == 0
                && is0.get("id") instanceof Short && ((Short) is0.get("id")) == 1
                && is0.get("Count") instanceof Byte && ((Byte) is0.get("Count")) == 64
                && is0.get("Damage") instanceof Short && ((Short) is0.get("Damage")) == 0,
                "Inventory 件 0415 键形（主槽0）");
        Map<?, ?> is100 = (Map<?, ?>) inv4.get(2);
        ok(((Byte) is100.get("Slot")) == 100 && ((Short) is100.get("id")) == 298,
                "甲槽 100 形制保留");
        Map<String, Object> root4 = NbtReader.readGz(java.nio.file.Files.readAllBytes(
                ChunkExport.chunkFile(dir4, 10, 268435428).toPath()));
        Map<?, ?> lv4 = (Map<?, ?>) root4.get("Level");
        List<?> ents4 = (List<?>) lv4.get("Entities");
        ok(ents4 != null && ents4.size() == 1, "Item 实体入桶");
        Map<?, ?> itemEnt = (Map<?, ?>) ents4.get(0);
        ok("Item".equals(itemEnt.get("id")), "实体 id=Item");
        Map<?, ?> ic4 = (Map<?, ?>) itemEnt.get("Item");
        ok(ic4 != null && ic4.get("id") instanceof Short && ((Short) ic4.get("id")) == 4
                && ic4.get("Count") instanceof Byte && ((Byte) ic4.get("Count")) == 12
                && ic4.get("Damage") instanceof Short && ((Short) ic4.get("Damage")) == 0,
                "Item 子件 0415 键形");
        // 响亮拒腿：playerInv 非表/件缺键=IOException
        threw = false;
        try {
            SaveAssemble.assemble(new File(dir, "z"), SaveAssemble.parse(
                    "{\"time\":0,\"spawnX\":0,\"spawnY\":64,\"spawnZ\":0,\"chunks\":[],"
                            + "\"playerInv\":[{\"s\":0,\"id\":1}]}"), 1L);
        } catch (java.io.IOException e) {
            threw = true;
        }
        ok(threw, "playerInv 件缺 count/dmg 响亮拒");
        deleteTree(dir);
    }

    // [E1] 容器 TE 值腿（账本 §52）：export.tiles→chunk TileEntities 0415 键形。
    void testSaveAssembleTiles() throws Exception {
        File dir = new File(System.getProperty("java.io.tmpdir"),
                "mcaut\\saveastile-" + System.currentTimeMillis());
        int idx = ChunkExport.blockIndex(1, 64, 2);
        String blocksRle = "0:" + idx + "|4:1|0:" + (ChunkExport.BLOCKS_LEN - idx - 1);
        // chunk (10, 268435428=游戏约定 -448>>>4) 覆盖 x∈[160,176) z∈[−448,−432)；
        // chest 落 (165,64,−440)、
        // furnace 落 (170,64,−435) 同件；far chest (5,64,5) 不在导出件=丢弃计数。
        String export = "{\"versionId\":\"inf-20100313\",\"time\":500,\"spawnX\":8,\"spawnY\":64,"
                + "\"spawnZ\":8,\"chunks\":[{\"x\":10,\"z\":268435428,\"blocks\":\"" + blocksRle
                + "\"}],\"loaded\":1,"
                + "\"tiles\":["
                + "{\"kind\":\"Chest\",\"x\":165,\"y\":64,\"z\":-440,\"slots\":["
                + "{\"slot\":0,\"id\":265,\"count\":3,\"damage\":0},"
                + "{\"slot\":5,\"id\":20,\"count\":1,\"damage\":4}]},"
                + "{\"kind\":\"Furnace\",\"x\":170,\"y\":64,\"z\":-435,\"slots\":["
                + "{\"slot\":0,\"id\":15,\"count\":2,\"damage\":0}],"
                + "\"burn\":120,\"burnTotal\":1600,\"cook\":80},"
                + "{\"kind\":\"Chest\",\"x\":5,\"y\":64,\"z\":5,\"slots\":[]}],"
                + "\"dirtyMissing\":[]}";
        SaveAssemble.assemble(dir, SaveAssemble.parse(export), 9L);
        Map<String, Object> root = NbtReader.readGz(java.nio.file.Files.readAllBytes(
                ChunkExport.chunkFile(dir, 10, 268435428).toPath()));
        Map<?, ?> lv = (Map<?, ?>) root.get("Level");
        List<?> tiles = (List<?>) lv.get("TileEntities");
        ok(tiles != null && tiles.size() == 2, "TileEntities 分桶=2（far chest 丢弃不落盘）");
        Map<?, ?> chest = (Map<?, ?>) tiles.get(0);
        ok("Chest".equals(chest.get("id")), "chest id 串");
        ok(chest.get("x") instanceof Integer && ((Integer) chest.get("x")) == 165
                && ((Integer) chest.get("y")) == 64 && ((Integer) chest.get("z")) == -440,
                "chest x/y/z Integer 键形");
        List<?> ci = (List<?>) chest.get("Items");
        ok(ci != null && ci.size() == 2, "chest Items 两件");
        Map<?, ?> s0 = (Map<?, ?>) ci.get(0);
        ok(s0.get("Slot") instanceof Byte && ((Byte) s0.get("Slot")) == 0
                && s0.get("id") instanceof Integer && ((Integer) s0.get("id")) == 265
                && ((Integer) s0.get("Count")) == 3 && ((Integer) s0.get("Damage")) == 0,
                "chest slot0 {Slot Byte,id/Count/Damage}");
        Map<?, ?> s5 = (Map<?, ?>) ci.get(1);
        ok(((Byte) s5.get("Slot")) == 5 && ((Integer) s5.get("id")) == 20
                && ((Integer) s5.get("Damage")) == 4, "chest slot5 damage 透传");
        ok(!chest.containsKey("BurnTime") && !chest.containsKey("CookTime"),
                "Chest 无 BurnTime/CookTime 键");
        Map<?, ?> fur = (Map<?, ?>) tiles.get(1);
        ok("Furnace".equals(fur.get("id")), "furnace id 串");
        ok(fur.get("BurnTime") instanceof Short && ((Short) fur.get("BurnTime")) == 120
                && fur.get("CookTime") instanceof Short && ((Short) fur.get("CookTime")) == 80,
                "furnace BurnTime/CookTime Short");
        List<?> fi = (List<?>) fur.get("Items");
        ok(fi != null && fi.size() == 1 && ((Byte) ((Map<?, ?>) fi.get(0)).get("Slot")) == 0
                && ((Integer) ((Map<?, ?>) fi.get(0)).get("id")) == 15,
                "furnace Items slot0 id15");
        // 响亮拒腿：tiles 元素 kind 非 Chest/Furnace=IOException
        boolean threw = false;
        try {
            SaveAssemble.assemble(new File(dir, "x"), SaveAssemble.parse(
                    "{\"time\":0,\"spawnX\":0,\"spawnY\":64,\"spawnZ\":0,\"chunks\":[],"
                            + "\"tiles\":[{\"kind\":\"Barrel\",\"x\":1,\"y\":2,\"z\":3,\"slots\":[]}]}"),
                    1L);
        } catch (java.io.IOException e) {
            threw = true;
        }
        ok(threw, "tiles 非法 kind 响亮拒");
        deleteTree(dir);
    }

    public static void main(String[] args) throws Exception {
        StorageTest t = new StorageTest();
        t.testAllTagTypes();
        t.testTruncated();
        t.testIndexFormulas();
        t.testRle();
        t.testB36Path();
        t.testPresentFalse();
        t.testFullChunkExport();
        t.testWriterRoundtrip();
        t.testWriterLoudRejects();
        t.testWriterRealLevelDat();
        t.testRegionWriterRoundtrip();
        t.testSaveAssembleRoundtrip();
        t.testSaveAssembleEntities();
        t.testSaveAssembleTiles();
        System.out.println("TOTAL pass=" + pass + " fail=" + fail);
        if (fail > 0) {
            System.exit(1);
        }
    }
}
