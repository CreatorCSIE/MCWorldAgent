package com.mcworldagent.agent;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * agent 侧 NBT 编解码器（L-34 codec 批，外挂 save 线 B 档地基）。
 * 零依赖纯 JDK（agent jar 注入游戏 JVM，不得引 storage 模块/第三方）；
 * 树模型与姊妹模块 storage/NbtReader 同形：Compound=LinkedHashMap<String,Object>
 * （保序=写回字节序稳定）、List=NbtList extends ArrayList<Object>（读入件；写出
 * 兼容手工 ArrayList）、标量=装箱 Byte/Short/Integer/
 * Long/Float/Double、ByteArray=byte[]、IntArray=int[]、String=String（writeUTF
 * 修改式 UTF-8，与 Notch NbtBase 同源，\u0000 可往返）。
 * 根节点保真：Root{type,name,value} 三段全保（0327 实盘 level.dat/chunk 根名恒=
 * ""，根下唯一子 compound 分别="Data"/"Level"——根名与子件名禁混账）。
 * 字节恒等纪律：write(read(x)) 的 NBT 载荷段逐字节恒等（gzip 文件级恒等不可求——
 * 原版头 OS=0xFF，java.util.zip 写 OS=0，且 deflate 级别异源；单测按载荷段断言）。
 * 列表元素型：读入保型（NbtList.elementType——原版空表型字节=1 非 0，0327 实盘
 * Inventory/TileEntities 钉证），写出 NbtList 用盘上型、手工 ArrayList 走首元素
 * 推导（空=0），混型=IOException 响亮。完整性：read 必须消费全部字节，
 * 多尾/截断=异常；
 * 递归深度≤512（原版上限同款，防恶意件爆栈）。
 */
public final class NbtCodec {

    public static final int TAG_END = 0;
    public static final int TAG_BYTE = 1;
    public static final int TAG_SHORT = 2;
    public static final int TAG_INT = 3;
    public static final int TAG_LONG = 4;
    public static final int TAG_FLOAT = 5;
    public static final int TAG_DOUBLE = 6;
    public static final int TAG_BYTE_ARRAY = 7;
    public static final int TAG_STRING = 8;
    public static final int TAG_LIST = 9;
    public static final int TAG_COMPOUND = 10;
    public static final int TAG_INT_ARRAY = 11;

    private static final int MAX_DEPTH = 512;

    private NbtCodec() {
    }

    /** 根节点三段保真载体。 */
    public static final class Root {
        public final int type;
        public final String name;
        public final Object value;

        public Root(int type, String name, Object value) {
            this.type = type;
            this.name = name;
            this.value = value;
        }
    }

    /**
     * 保型列表载体（字节恒等关键腿）：原版空 ListTag 型字节=1（TAG_Byte 默认，
     * 0327 实盘 level.dat Inventory / chunk TileEntities/Entities 全=01 00000000，
     * 非 0——空表推导丢型必破恒等）。read 产 NbtList(elementType=盘上型字节)；
     * write 对 NbtList 用 elementType（元素型逐验，违例=IOException 响亮），
     * 对手工 ArrayList 走首元素推导（空=0）。
     */
    public static final class NbtList extends ArrayList<Object> {
        public int elementType;

        public NbtList(int elementType) {
            super();
            this.elementType = elementType;
        }

        public NbtList(int elementType, int cap) {
            super(cap);
            this.elementType = elementType;
        }
    }

    /** 值→TAG 型号（树模型唯一合法类型面，越界=IllegalArgumentException 响亮）。 */
    public static int tagOf(Object v) {
        if (v instanceof Byte) {
            return TAG_BYTE;
        }
        if (v instanceof Short) {
            return TAG_SHORT;
        }
        if (v instanceof Integer) {
            return TAG_INT;
        }
        if (v instanceof Long) {
            return TAG_LONG;
        }
        if (v instanceof Float) {
            return TAG_FLOAT;
        }
        if (v instanceof Double) {
            return TAG_DOUBLE;
        }
        if (v instanceof byte[]) {
            return TAG_BYTE_ARRAY;
        }
        if (v instanceof String) {
            return TAG_STRING;
        }
        if (v instanceof List) {
            return TAG_LIST;
        }
        if (v instanceof Map) {
            return TAG_COMPOUND;
        }
        if (v instanceof int[]) {
            return TAG_INT_ARRAY;
        }
        throw new IllegalArgumentException("not an NBT value: " + (v == null ? "null" : v.getClass().getName()));
    }

    // ---------------- 读 ----------------

    /** gzip .dat 字节 → Root（含根名）。 */
    public static Root readGz(byte[] gzipped) throws IOException {
        return read(gunzip(gzipped));
    }

    /** 未压缩 NBT 载荷字节 → Root（含全消费校验）。 */
    public static Root read(byte[] raw) throws IOException {
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(raw));
        int t = in.readUnsignedByte();
        String name = in.readUTF();
        Object v = readValue(in, t, 1);
        if (in.available() != 0) {
            throw new IOException("NBT trailing bytes: " + in.available());
        }
        return new Root(t, name, v);
    }

    private static Object readValue(DataInputStream in, int type, int depth) throws IOException {
        if (depth > MAX_DEPTH) {
            throw new IOException("NBT depth>" + MAX_DEPTH);
        }
        switch (type) {
            case TAG_END:
                return null;
            case TAG_BYTE:
                return Byte.valueOf(in.readByte());
            case TAG_SHORT:
                return Short.valueOf(in.readShort());
            case TAG_INT:
                return Integer.valueOf(in.readInt());
            case TAG_LONG:
                return Long.valueOf(in.readLong());
            case TAG_FLOAT:
                return Float.valueOf(in.readFloat());
            case TAG_DOUBLE:
                return Double.valueOf(in.readDouble());
            case TAG_BYTE_ARRAY: {
                int n = in.readInt();
                if (n < 0 || n > in.available()) {
                    throw new IOException("bad byte[] len " + n);
                }
                byte[] b = new byte[n];
                in.readFully(b);
                return b;
            }
            case TAG_STRING:
                return in.readUTF();
            case TAG_LIST: {
                int et = in.readUnsignedByte();
                int n = in.readInt();
                if (n < 0 || n > 64 * 1024 * 1024) {
                    throw new IOException("bad list size " + n);
                }
                List<Object> l = new NbtList(et, n == 0 ? 0 : Math.min(n, 4096));
                for (int i = 0; i < n; i++) {
                    l.add(readValue(in, et, depth + 1));
                }
                return l;
            }
            case TAG_COMPOUND: {
                Map<String, Object> m = new LinkedHashMap<String, Object>();
                for (;;) {
                    int t = in.readUnsignedByte();
                    if (t == TAG_END) {
                        return m;
                    }
                    String k = in.readUTF();
                    m.put(k, readValue(in, t, depth + 1));
                }
            }
            case TAG_INT_ARRAY: {
                int n = in.readInt();
                if (n < 0 || n > 64 * 1024 * 1024) {
                    throw new IOException("bad int[] len " + n);
                }
                int[] a = new int[n];
                for (int i = 0; i < n; i++) {
                    a[i] = in.readInt();
                }
                return a;
            }
            default:
                throw new IOException("unknown tag type " + type);
        }
    }

    // ---------------- 写 ----------------

    /** Root → 未压缩 NBT 载荷字节（读入什么型就写回什么型，字节恒等面）。 */
    public static byte[] write(Root root) throws IOException {
        ByteArrayOutputStream bo = new ByteArrayOutputStream(4096);
        DataOutputStream out = new DataOutputStream(bo);
        out.writeByte(root.type);
        out.writeUTF(root.name);
        writeValue(out, root.type, root.value, 1);
        out.flush();
        return bo.toByteArray();
    }

    /** Root → gzip .dat 字节（头 OS 字段=java.util.zip 默认，非原版 0xFF——
     *  文件级恒等不承诺，载荷级恒等由 write() 保证）。 */
    public static byte[] writeGz(Root root) throws IOException {
        ByteArrayOutputStream bo = new ByteArrayOutputStream(4096);
        GZIPOutputStream g = new GZIPOutputStream(bo);
        try {
            g.write(write(root));
        } finally {
            g.finish();
            g.close();
        }
        return bo.toByteArray();
    }

    private static void writeValue(DataOutputStream out, int type, Object v, int depth) throws IOException {
        if (depth > MAX_DEPTH) {
            throw new IOException("NBT depth>" + MAX_DEPTH);
        }
        switch (type) {
            case TAG_END:
                break;
            case TAG_BYTE:
                out.writeByte(((Byte) v).byteValue());
                break;
            case TAG_SHORT:
                out.writeShort(((Short) v).shortValue());
                break;
            case TAG_INT:
                out.writeInt(((Integer) v).intValue());
                break;
            case TAG_LONG:
                out.writeLong(((Long) v).longValue());
                break;
            case TAG_FLOAT:
                out.writeFloat(((Float) v).floatValue());
                break;
            case TAG_DOUBLE:
                out.writeDouble(((Double) v).doubleValue());
                break;
            case TAG_BYTE_ARRAY:
                out.writeInt(((byte[]) v).length);
                out.write((byte[]) v);
                break;
            case TAG_STRING:
                out.writeUTF((String) v);
                break;
            case TAG_LIST: {
                List<?> l = (List<?>) v;
                int et = l.isEmpty()
                        ? (v instanceof NbtList ? ((NbtList) v).elementType : TAG_END)
                        : tagOf(l.get(0));
                out.writeByte(et);
                out.writeInt(l.size());
                for (int i = 0; i < l.size(); i++) {
                    if (tagOf(l.get(i)) != et) {
                        throw new IOException("mixed list at element " + i);
                    }
                    writeValue(out, et, l.get(i), depth + 1);
                }
                break;
            }
            case TAG_COMPOUND: {
                Map<?, ?> m = (Map<?, ?>) v;
                for (Map.Entry<?, ?> e : m.entrySet()) {
                    String k = String.valueOf(e.getKey());
                    int t = tagOf(e.getValue());
                    out.writeByte(t);
                    out.writeUTF(k);
                    writeValue(out, t, e.getValue(), depth + 1);
                }
                out.writeByte(TAG_END);
                break;
            }
            case TAG_INT_ARRAY: {
                int[] a = (int[]) v;
                out.writeInt(a.length);
                for (int i = 0; i < a.length; i++) {
                    out.writeInt(a[i]);
                }
                break;
            }
            default:
                throw new IOException("unknown tag type " + type);
        }
    }

    // ---------------- gzip ----------------

    /** gzip 字节 → 未压缩载荷。 */
    public static byte[] gunzip(byte[] gzipped) throws IOException {
        ByteArrayOutputStream bo = new ByteArrayOutputStream(Math.max(64, gzipped.length * 4));
        GZIPInputStream g = new GZIPInputStream(new ByteArrayInputStream(gzipped));
        byte[] b = new byte[8192];
        int n;
        while ((n = g.read(b)) > 0) {
            bo.write(b, 0, n);
        }
        g.close();
        return bo.toByteArray();
    }
}
