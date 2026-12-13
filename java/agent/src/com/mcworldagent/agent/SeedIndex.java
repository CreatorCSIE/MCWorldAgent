package com.mcworldagent.agent;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.TreeMap;

/**
 * [种子持久化批，账本 §122 方案 C 兑现/§128] CreatedOn→种子中心索引。
 * 落位=gameDir 单件 mca-seeds.json（gameDir≈user.dir：Indev 裸窗 capturedSaveDir
 * 永不解析=§121⑥a 教训，save op 缺省同锚先例 CommandChannel L80）；
 * 键=CreatedOn（World.createdOnF 反射读，epoch 毫秒十进制串），
 * 值={versionId, seed, name, size, recordedAt}。文件名不参与真相判定——
 * mclevel 改名/复制零影响；json 失联=响亮 unknown 显性降级（§10.4）。
 * 写侧=GEN_SEED 捕获成功即写（不等存盘）；读侧=盘载世界 createdOn 查表。
 * 协议=MiniJson 装载面同语法（无 null/数组/浮点，嵌套≤2，parseFile 限额）；
 * 本类自带序列化腿（MiniJson 只读不写）。容错：读侧坏件=miss 响亮
 * （SEED_INDEX_ERR），写侧坏件=拒写不覆盖（防数据灭失）；tmp+rename 落盘。
 * 线程：调用腿全在游戏线程（GEN_SEED 钩/onTick 缓存），synchronized 兜底。
 */
public final class SeedIndex {

    static final String FILE_NAME = "mca-seeds.json";

    private SeedIndex() {
    }

    /** gameDir 锚点（与 save op 缺省同锚；attic-cli 以 gameDir 为 cwd 启动）。 */
    public static File indexFile() {
        return new File(System.getProperty("user.dir"), FILE_NAME);
    }

    /** 记录一条（键已存在=覆盖为最新捕获，同 CreatedOn 双录=改名重生成罕见态）。 */
    public static synchronized boolean record(File f, String createdOn, String versionId,
            long seed, String name, String size) {
        try {
            TreeMap<String, Object> root = load(f);
            if (root == null) {
                MCAHooks.log("SEED_INDEX_ERR refuse-write corrupt " + f.getAbsolutePath());
                return false;
            }
            TreeMap<String, Object> e = new TreeMap<String, Object>();
            e.put("versionId", versionId);
            e.put("seed", Long.valueOf(seed));
            if (name != null) {
                e.put("name", name);
            }
            if (size != null) {
                e.put("size", size);
            }
            e.put("recordedAt", Long.valueOf(System.currentTimeMillis()));
            root.put(createdOn, e);
            String text = dump(root);
            if (text.length() > 65536) {
                MCAHooks.log("SEED_INDEX_ERR oversize refuse " + text.length());
                return false;
            }
            File tmp = new File(f.getParentFile(), FILE_NAME + ".tmp");
            FileOutputStream fo = new FileOutputStream(tmp);
            try {
                fo.write(text.getBytes("UTF-8"));
            } finally {
                fo.close();
            }
            if (f.exists() && !f.delete()) {
                MCAHooks.log("SEED_INDEX_ERR rename-prep delete-fail " + f.getAbsolutePath());
            }
            if (!tmp.renameTo(f)) {
                // rename 失败（Windows 瞬时锁）=直写兜底
                FileOutputStream fd = new FileOutputStream(f);
                try {
                    fd.write(text.getBytes("UTF-8"));
                } finally {
                    fd.close();
                }
            }
            return true;
        } catch (Throwable t) {
            MCAHooks.log("SEED_INDEX_ERR record " + t);
            return false;
        }
    }

    /** 查询一条：命中=种子；缺记录/坏件=null（响亮由调用腿落）。 */
    public static synchronized Long lookup(File f, String createdOn) {
        try {
            TreeMap<String, Object> root = load(f);
            if (root == null) {
                MCAHooks.log("SEED_INDEX_ERR lookup corrupt " + f.getAbsolutePath());
                return null;
            }
            Object v = root.get(createdOn);
            if (!(v instanceof Map)) {
                return null;
            }
            Object s = ((Map<?, ?>) v).get("seed");
            return s instanceof Long ? (Long) s : null;
        } catch (Throwable t) {
            MCAHooks.log("SEED_INDEX_ERR lookup " + t);
            return null;
        }
    }

    /** 读全件→有序表；缺件=空表；坏件（解析失败/非对象值）=null 判决拒用。 */
    @SuppressWarnings("unchecked")
    private static TreeMap<String, Object> load(File f) {
        if (!f.isFile()) {
            return new TreeMap<String, Object>();
        }
        InputStream in = null;
        try {
            in = new FileInputStream(f);
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            int total = 0;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > 65536) {
                    return null;
                }
                b.write(buf, 0, n);
            }
            Map<String, Object> m = MiniJson.parseFile(new String(b.toByteArray(), "UTF-8"));
            TreeMap<String, Object> root = new TreeMap<String, Object>();
            for (Map.Entry<String, Object> e : m.entrySet()) {
                if (!(e.getValue() instanceof Map)) {
                    return null; // 异形值=坏件
                }
                root.put(e.getKey(), new TreeMap<String, Object>(
                        (Map<String, Object>) e.getValue()));
            }
            return root;
        } catch (Throwable t) {
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    /** 序列化（TreeMap 全序=确定性字节；String/Long 值域，转义最小集）。 */
    @SuppressWarnings("unchecked")
    static String dump(TreeMap<String, Object> root) {
        StringBuilder b = new StringBuilder(1024);
        b.append('{');
        boolean first = true;
        for (Map.Entry<String, Object> e : root.entrySet()) {
            if (!first) {
                b.append(',');
            }
            first = false;
            b.append('"').append(esc(e.getKey())).append("\":{");
            Map<String, Object> v = (Map<String, Object>) e.getValue();
            boolean f2 = true;
            for (Map.Entry<String, Object> iv : v.entrySet()) {
                if (!f2) {
                    b.append(',');
                }
                f2 = false;
                b.append('"').append(esc(iv.getKey())).append("\":");
                Object x = iv.getValue();
                if (x instanceof Long) {
                    b.append(((Long) x).longValue());
                } else if (x instanceof String) {
                    b.append('"').append(esc((String) x)).append('"');
                } else {
                    throw new IllegalArgumentException("bad value " + iv.getKey());
                }
            }
            b.append('}');
        }
        return b.append('}').toString();
    }

    private static String esc(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\\') {
                b.append('\\').append(c);
            } else if (c < 0x20) {
                b.append(String.format("\\u%04x", Integer.valueOf(c)));
            } else {
                b.append(c);
            }
        }
        return b.toString();
    }
}
