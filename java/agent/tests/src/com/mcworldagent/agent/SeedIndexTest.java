// [种子持久化批，账本 §128] SeedIndex 台架：合成向量读写回环+转义+坏件拒写
// 不覆盖+oversize 拒写+确定性字节+lookup 缺记录/异形值=null 响亮面。
// 不经游戏反射（createdOnF 反射腿=活窗判决），本件只钉索引层协议。
package com.mcworldagent.agent;

import java.io.File;
import java.io.FileInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import java.util.TreeMap;

public class SeedIndexTest {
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

    static String read(File f) throws Exception {
        FileInputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                b.write(buf, 0, n);
            }
            return new String(b.toByteArray(), "UTF-8");
        } finally {
            in.close();
        }
    }

    static void write(File f, String text) throws Exception {
        java.io.FileOutputStream o = new java.io.FileOutputStream(f);
        try {
            o.write(text.getBytes("UTF-8"));
        } finally {
            o.close();
        }
    }

    public static void main(String[] args) throws Exception {
        File dir = new File(System.getProperty("java.io.tmpdir"), "mca-seedtest-" + System.nanoTime());
        dir.mkdirs();
        File f = new File(dir, SeedIndex.FILE_NAME);

        // 1. 缺件=空表：lookup 响亮 null，record 成功建件
        eq("missing-file lookup", null, SeedIndex.lookup(f, "1796741918425"));
        ok(SeedIndex.record(f, "1796741918425", "in-20100130", -8123456789012L,
                "A Nice World", "257x128x257"), "record#1");

        // 2. 回环：命中=种子（含负 long 48bit 全域），缺键=null
        eq("hit seed", Long.valueOf(-8123456789012L), SeedIndex.lookup(f, "1796741918425"));
        eq("miss key", null, SeedIndex.lookup(f, "1796741918426"));

        // 3. 追加+覆盖同键=最新值
        ok(SeedIndex.record(f, "1797132170015", "in-20100223", 42L, "Grimpen", "128x64x128"),
                "record#2");
        ok(SeedIndex.record(f, "1796741918425", "in-20100130", 99L, "Renamed", "256x64x256"),
                "record#3 overwrite");
        eq("overwrite hit", Long.valueOf(99L), SeedIndex.lookup(f, "1796741918425"));

        // 4. 盘载回读=MiniJson 严格面可解析（无 null/数组/浮点，嵌套=2）
        Map<String, Object> m = MiniJson.parseFile(read(f));
        eq("root keys", Integer.valueOf(2), Integer.valueOf(m.size()));
        Map e = (Map) m.get("1796741918425");
        eq("entry versionId", "in-20100130", e.get("versionId"));
        eq("entry seed", Long.valueOf(99L), e.get("seed"));
        eq("entry name", "Renamed", e.get("name"));
        eq("entry size", "256x64x256", e.get("size"));
        ok(e.get("recordedAt") instanceof Long, "entry recordedAt is long");

        // 5. 转义向量：name 含引号/反斜杠/控制符 → dump→parse 回环值不变
        ok(SeedIndex.record(f, "1", "in-20100213", 7L, "a\"b\\c\nd", "8x8x8"), "record esc");
        eq("esc lookup", Long.valueOf(7L), SeedIndex.lookup(f, "1"));
        Map e2 = (Map) MiniJson.parseFile(read(f)).get("1");
        eq("esc name roundtrip", "a\"b\\c\nd", e2.get("name"));

        // 6. 确定性字节：同表两次 dump 全等（TreeMap 全序）
        TreeMap<String, Object> t1 = new TreeMap<String, Object>();
        ok(SeedIndex.record(f, "2", "zz", 1L, null, null), "record no-name");
        String a = read(f);
        eq("no-name entry has no name key", Boolean.FALSE,
                Boolean.valueOf(((Map) MiniJson.parseFile(a).get("2")).containsKey("name")));
        ok(a.indexOf("null") < 0, "no null literal in file");
        // 键全序断言（1 < 1796... < 1797... < 2 字典序）
        int p1 = a.indexOf("\"1\":");
        int p2 = a.indexOf("\"1796741918425\":");
        int p3 = a.indexOf("\"2\":");
        ok(p1 >= 0 && p1 < p2 && p2 < p3, "key order lexicographic: " + p1 + "/" + p2 + "/" + p3);

        // 7. 坏件=拒写不覆盖（文件保持坏件原样，绝不半写）+lookup null 响亮
        write(f, "{oops");
        ok(!SeedIndex.record(f, "3", "zz", 2L, "n", "s"), "record refuses corrupt");
        eq("corrupt untouched", "{oops", read(f));
        eq("corrupt lookup", null, SeedIndex.lookup(f, "1"));
        // 异形值（顶层键值非对象）也判坏
        write(f, "{\"k\":\"v\"}");
        eq("bad-shape lookup", null, SeedIndex.lookup(f, "k"));
        ok(!SeedIndex.record(f, "4", "zz", 2L, "n", "s"), "record refuses bad-shape");

        // 8. oversize 拒写（>65536 字符）
        for (int i = 0; i < 600; i++) {
            SeedIndex.record(f, "x" + i, "in-20100130", i,
                    "name-value-padding-to-grow-the-index-file-size-quickly-xx", "256x128x256");
        }
        ok(f.length() > 0, "grew file");
        // 继续灌到越限（record 内部 dump>65536 拒写=返回 false）
        boolean refused = false;
        for (int i = 600; i < 5000 && !refused; i++) {
            refused = !SeedIndex.record(f, "y" + i, "in-20100130", i,
                    "name-value-padding-to-grow-the-index-file-size-quickly-yy", "256x128x256");
        }
        ok(refused, "oversize refuse leg");

        // 9. indexFile 锚=user.dir/mca-seeds.json
        eq("indexFile name", "mca-seeds.json", SeedIndex.indexFile().getName());
        eq("indexFile dir", new File(System.getProperty("user.dir")),
                SeedIndex.indexFile().getParentFile());

        // 清理
        File[] fs = dir.listFiles();
        for (int i = 0; i < fs.length; i++) {
            fs[i].delete();
        }
        dir.delete();
        System.out.println("SeedIndexTest PASS checks=" + checks);
    }
}
