// [L-34 codec 批 2026-11-30] agent 侧 NbtCodec 无头单测：
// 1. 合成向量：TAG 全集（0-11）写读往返+重写字节恒等；
// 2. 边距：空表/空串/\u0000（修改式 UTF-8）/Long 极值/负浮点/嵌套表；
// 3. 响亮拒绝：混型表、多尾字节、截断、未知型、深度>512、非 NBT 值；
// 4. 真盘样本（0327 活体 World3，缺件=记 skip 绿，StorageTest 同纪律）：
//    两件根名恒=""（空串），根下唯一子 compound：level.dat="Data"、
//    chunk c.x.z.dat="Level"（账本"根 Level"实为 chunk 子件名，本批件级对榫钉正）；
//    字节恒等判据=NBT 载荷段（gzip 头 OS 字段原版 0xFF≠java.util.zip 0，
//    文件级恒等不可求，见 NbtCodec 类注）。
package com.mcworldagent.agent;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NbtCodecTest {
    static int checks = 0;
    static int skips = 0;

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

    interface R {
        void run() throws Exception;
    }

    static void throwsIo(String n, R r) {
        checks++;
        try {
            r.run();
            System.out.println("FAIL(no throw): " + n);
            throw new RuntimeException("expected IOException: " + n);
        } catch (Exception e) {
            ok(e instanceof java.io.IOException
                    || e instanceof IllegalArgumentException
                    || (e.getCause() instanceof java.io.IOException),
                    n + " threw " + e);
        }
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        // ---- 1. 合成全型向量 ----
        Map<String, Object> c = new LinkedHashMap<String, Object>();
        c.put("b", Byte.valueOf((byte) -128));
        c.put("s", Short.valueOf((short) -32768));
        c.put("i", Integer.valueOf(-2147483648));
        c.put("l", Long.valueOf(-9223372036854775808L));
        c.put("f", Float.valueOf(-1.5f));
        c.put("d", Double.valueOf(-2.25d));
        c.put("ba", new byte[] { 1, 2, 3 });
        c.put("ia", new int[] { 7, -7 });
        c.put("st", "hello");
        List<Object> ld = new ArrayList<Object>();
        ld.add(Double.valueOf(1.5));
        ld.add(Double.valueOf(2.5));
        c.put("ld", ld);
        List<Object> lf = new ArrayList<Object>();
        lf.add(Float.valueOf(3.5f));
        c.put("lf", lf);
        List<Object> le = new ArrayList<Object>();
        c.put("le", le);
        List<Object> lsub = new ArrayList<Object>();
        Map<String, Object> sub = new LinkedHashMap<String, Object>();
        sub.put("x", Integer.valueOf(42));
        lsub.add(sub);
        c.put("lc", lsub);
        NbtCodec.Root r1 = new NbtCodec.Root(NbtCodec.TAG_COMPOUND, "Data", c);
        byte[] raw = NbtCodec.write(r1);
        NbtCodec.Root r2 = NbtCodec.read(raw);
        eq("synthetic root name", "Data", r2.name);
        eq("synthetic root type", Integer.valueOf(NbtCodec.TAG_COMPOUND), Integer.valueOf(r2.type));
        eq("synthetic rewrite identity", true, Arrays.equals(raw, NbtCodec.write(r2)));
        eq("synthetic deep-equal", true, deepEquals(NbtCodec.read(NbtCodec.write(r2)).value, r2.value));
        Map<String, Object> g = (Map<String, Object>) r2.value;
        eq("byte min", Byte.valueOf((byte) -128), g.get("b"));
        eq("long min", Long.valueOf(Long.MIN_VALUE), g.get("l"));
        eq("double", Double.valueOf(-2.25d), g.get("d"));
        eq("ba", true, Arrays.equals(new byte[] { 1, 2, 3 }, (byte[]) g.get("ba")));
        eq("ia", true, Arrays.equals(new int[] { 7, -7 }, (int[]) g.get("ia")));
        eq("list double", ld, g.get("ld"));
        eq("list float", lf, g.get("lf"));
        eq("empty list", le, g.get("le"));
        eq("nested compound", sub, ((List<Object>) g.get("lc")).get(0));

        // ---- 2. 边距 ----
        Map<String, Object> z = new LinkedHashMap<String, Object>();
        z.put("", "");
        z.put("nul", "a\u0000b");
        z.put("max", Long.valueOf(Long.MAX_VALUE));
        z.put("emptyC", new LinkedHashMap<String, Object>());
        NbtCodec.Root rz = new NbtCodec.Root(NbtCodec.TAG_COMPOUND, "", z);
        byte[] rz1 = NbtCodec.write(rz);
        NbtCodec.Root rz2 = NbtCodec.read(rz1);
        eq("root empty name", "", rz2.name);
        eq("edge rewrite identity", true, Arrays.equals(rz1, NbtCodec.write(rz2)));
        Map<String, Object> gz2 = (Map<String, Object>) rz2.value;
        eq("nul string", "a\u0000b", gz2.get("nul"));
        eq("empty compound", new LinkedHashMap<String, Object>(), gz2.get("emptyC"));

        // ---- 3. 响亮拒绝 ----
        throwsIo("mixed list reject", new R() {
            public void run() throws Exception {
                List<Object> m = new ArrayList<Object>();
                m.add(Integer.valueOf(1));
                m.add(Double.valueOf(2));
                NbtCodec.write(new NbtCodec.Root(NbtCodec.TAG_COMPOUND, "x",
                        singleton("k", m)));
            }
        });
        throwsIo("trailing bytes reject", new R() {
            public void run() throws Exception {
                byte[] t = NbtCodec.write(new NbtCodec.Root(NbtCodec.TAG_COMPOUND, "x",
                        singleton("k", Integer.valueOf(1))));
                byte[] bad = Arrays.copyOf(t, t.length + 1);
                NbtCodec.read(bad);
            }
        });
        throwsIo("truncated reject", new R() {
            public void run() throws Exception {
                byte[] t = NbtCodec.write(new NbtCodec.Root(NbtCodec.TAG_COMPOUND, "x",
                        singleton("k", Integer.valueOf(1))));
                NbtCodec.read(Arrays.copyOf(t, t.length - 1));
            }
        });
        throwsIo("unknown tag reject", new R() {
            public void run() throws Exception {
                NbtCodec.read(new byte[] { 99, 0, 1, 120 });
            }
        });
        throwsIo("null value reject", new R() {
            public void run() throws Exception {
                NbtCodec.write(new NbtCodec.Root(NbtCodec.TAG_COMPOUND, "x",
                        singleton("k", null)));
            }
        });
        throwsIo("depth guard reject", new R() {
            public void run() throws Exception {
                Object deep = new LinkedHashMap<String, Object>();
                Map<String, Object> cur = new LinkedHashMap<String, Object>();
                deep = cur;
                for (int i = 0; i < 600; i++) {
                    Map<String, Object> nx = new LinkedHashMap<String, Object>();
                    cur.put("n", nx);
                    cur = nx;
                }
                NbtCodec.read(NbtCodec.write(new NbtCodec.Root(NbtCodec.TAG_COMPOUND, "", deep)));
            }
        });
        throwsIo("bad gzip reject", new R() {
            public void run() throws Exception {
                NbtCodec.readGz(new byte[] { 1, 2, 3 });
            }
        });

        // ---- 4. 真盘 0327 World3（缺件=skip 绿） ----
        String base = System.getProperty("mca.world3", "E:\\4k\\Infdev\\saves\\World3");
        File lvl = new File(base, "level.dat");
        File chnk = new File(base, "0" + File.separator + "0" + File.separator + "c.0.0.dat");
        if (lvl.isFile()) {
            byte[] fb = Files.readAllBytes(lvl.toPath());
            NbtCodec.Root lr = NbtCodec.readGz(fb);
            eq("level root name", "", lr.name);
            eq("level payload identity", true,
                    Arrays.equals(NbtCodec.write(lr), NbtCodec.gunzip(fb)));
            Map<String, Object> top = (Map<String, Object>) lr.value;
            ok(top.get("Data") instanceof Map, "level child Data=compound");
            Map<String, Object> d = (Map<String, Object>) top.get("Data");
            ok(d.get("Time") instanceof Long, "level Time=Long");
            ok(d.get("RandomSeed") instanceof Long, "level RandomSeed=Long");
            ok(d.get("LastPlayed") instanceof Long, "level LastPlayed=Long");
            ok(d.get("SizeOnDisk") instanceof Long, "level SizeOnDisk=Long");
            ok(d.get("SpawnX") instanceof Integer && d.get("SpawnY") instanceof Integer
                    && d.get("SpawnZ") instanceof Integer, "level SpawnXYZ=Integer");
            Map<String, Object> p = (Map<String, Object>) d.get("Player");
            ok(p != null, "level Player compound");
            eq("Player Pos size", Integer.valueOf(3), Integer.valueOf(((List<Object>) p.get("Pos")).size()));
            ok(((List<Object>) p.get("Pos")).get(0) instanceof Double, "Player Pos=List<Double>");
            ok(((List<Object>) p.get("Motion")).get(0) instanceof Double, "Player Motion=List<Double>");
            ok(((List<Object>) p.get("Rotation")).get(0) instanceof Float, "Player Rotation=List<Float>");
            ok(p.get("Health") instanceof Short, "Player Health=Short");
            eq("Player Air", Short.valueOf((short) 300), p.get("Air"));
            ok(p.get("Inventory") instanceof List, "Player Inventory=List");
            // 空表保型腿（原版盘上型字节=1，非 0——丢型即破字节恒等）
            eq("Inventory elementType", Integer.valueOf(NbtCodec.TAG_BYTE),
                    Integer.valueOf(((NbtCodec.NbtList) p.get("Inventory")).elementType));
            // writeGz 再读结构等值（gzip 载荷级往返）
            NbtCodec.Root lr2 = NbtCodec.readGz(NbtCodec.writeGz(lr));
            eq("level gz roundtrip equal", true, deepEquals(lr.value, lr2.value));
        } else {
            skips++;
            System.out.println("SKIP level.dat absent: " + lvl);
        }
        if (chnk.isFile()) {
            byte[] fb = Files.readAllBytes(chnk.toPath());
            NbtCodec.Root cr = NbtCodec.readGz(fb);
            eq("chunk root name", "", cr.name);
            eq("chunk payload identity", true,
                    Arrays.equals(NbtCodec.write(cr), NbtCodec.gunzip(fb)));
            Map<String, Object> ctop = (Map<String, Object>) cr.value;
            ok(ctop.get("Level") instanceof Map, "chunk child Level=compound");
            Map<String, Object> d = (Map<String, Object>) ctop.get("Level");
            eq("chunk Blocks len", Integer.valueOf(32768), Integer.valueOf(((byte[]) d.get("Blocks")).length));
            eq("chunk Data len", Integer.valueOf(16384), Integer.valueOf(((byte[]) d.get("Data")).length));
            eq("chunk SkyLight len", Integer.valueOf(16384), Integer.valueOf(((byte[]) d.get("SkyLight")).length));
            eq("chunk BlockLight len", Integer.valueOf(16384), Integer.valueOf(((byte[]) d.get("BlockLight")).length));
            eq("chunk HeightMap len", Integer.valueOf(256), Integer.valueOf(((byte[]) d.get("HeightMap")).length));
            ok(d.get("xPos") instanceof Integer && d.get("zPos") instanceof Integer, "chunk xPos/zPos=Integer");
            ok(d.get("TerrainPopulated") instanceof Byte, "chunk TerrainPopulated=Byte");
            ok(d.get("LastUpdate") instanceof Long, "chunk LastUpdate=Long");
            ok(d.get("Entities") instanceof List && ((List<Object>) d.get("Entities")).isEmpty(),
                    "chunk Entities empty list");
            eq("Entities elementType", Integer.valueOf(NbtCodec.TAG_BYTE),
                    Integer.valueOf(((NbtCodec.NbtList) d.get("Entities")).elementType));
            ok(d.get("TileEntities") instanceof List && ((List<Object>) d.get("TileEntities")).isEmpty(),
                    "chunk TileEntities empty list");
            eq("TileEntities elementType", Integer.valueOf(NbtCodec.TAG_BYTE),
                    Integer.valueOf(((NbtCodec.NbtList) d.get("TileEntities")).elementType));
        } else {
            skips++;
            System.out.println("SKIP chunk absent: " + chnk);
        }
        if (skips == 2) {
            System.out.println("NbtCodecTest FAIL: both real samples absent (fixture discipline)");
            System.exit(1);
        }
        System.out.println("NbtCodecTest PASS (" + checks + " checks, skips=" + skips + ")");
    }

    static Map<String, Object> singleton(String k, Object v) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put(k, v);
        return m;
    }

    /** 值语义深比（byte[]/int[] 身份 equals 不可用）。 */
    static boolean deepEquals(Object a, Object b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        if (a instanceof byte[]) {
            return b instanceof byte[] && Arrays.equals((byte[]) a, (byte[]) b);
        }
        if (a instanceof int[]) {
            return b instanceof int[] && Arrays.equals((int[]) a, (int[]) b);
        }
        if (a instanceof Map) {
            if (!(b instanceof Map)) {
                return false;
            }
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
        if (a instanceof List) {
            if (!(b instanceof List)) {
                return false;
            }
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
        return a.equals(b);
    }
}
