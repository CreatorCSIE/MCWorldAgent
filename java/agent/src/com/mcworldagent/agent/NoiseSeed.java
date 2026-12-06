package com.mcworldagent.agent;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Random;

/**
 * [L-48b] 噪声种子腿（账本 §39⑩ 取证兑现，§22⑤ 收口项）：
 * era 懒生成下"走过但未落盘"的区块重进=旧会话逐位复现，唯一通路=Perlin 噪声
 * 构造流还原。链（0313 实锤，0316/0320/0321 同字母、0325 字母分叉形同）：
 * provider(LOSG) → CPG（Random 持有者）→ Octaves×6 → Perlin[] → Perlin
 * {int[] a; double b,c,d}，public (Random)V 消费序=字段名序
 * b=nextDouble()*256 → c → d → nextInt(256) 洗牌 256 轮。
 *
 * capture：读每 Perlin 三 double → 2²² 枚举还原构造期 Random 状态 s1
 * （hi26 定位 s1 高 26 位，枚低 22 位；s2..s6 五段 next 校验 y/z 对齐）→
 * replaySeed=(((s1−0xB)×MULINV & MASK48) ^ 0x5DEECE66D（MULINV=MULT mod 2^48
 * 逆元=0xDFE05BCB1365，本批重算钉正；末步 XOR 常数=MULT 非 ADD，§39⑩ 誊写两处
 * 有误、单测恒等+往返双钉）。replay：new Perlin(new Random(seed)) 原位替换数组元素
 * ——三 double+洗牌数组全等，生成器行为逐位复现。
 *
 * 结构发现零新表槽（§39⑩ 判决，先例=ICPI 免钉）：从 provider 实例形状走链，
 * 目标类判据=实例 double 字段恰 3 个 + 声明构造器 (Random)V。遍历序=字段名序
 * （capture/replay 同函数同序，streams 下标对齐；同版跨会话类恒定）。
 * 形状不符一律响亮（UnsupportedOp/Rejected，宁死不静默）。
 */
public final class NoiseSeed {

    private NoiseSeed() {
    }

    // java.util.Random 常数（JLS 钉死，跨版本跨 jar 恒定）
    static final long MULT = 0x5DEECE66DL;
    static final long ADD = 0xBL;
    static final long MASK48 = (1L << 48) - 1;
    /** MULT 模 2^48 逆元（本批重算钉正：§39⑩ 誊写值 0x…1620 有误，
     *  恒等腿 MULT*MULINV & MASK48==1 单测实锤 = 0x0DFE05BCB1365）。 */
    static final long MULINV = 0xDFE05BCB1365L;

    /** 无解哨兵（非 Random 流 double → 2²² 枚举零命中）。 */
    static final long NO_SEED = Long.MIN_VALUE;

    /** 走链深度上限：LOSG(0)→CPG(1)→Octaves 字段扫描(2) 即达 Perlin[]。 */
    private static final int MAX_DEPTH = 2;

    /** capture 产物：streams 种子数组 + 形状指纹（Perlin 类名，跨会话对榫用）。
     *  [§86 案一] roots=各数组首元素（=噪声构造器根面：era 拓扑每 Octaves 根
     *  独立 new Random()，数组首 Perlin 的还原种子即该根构造期等价种子，6/7 枚）。 */
    public static final class Captured {
        public final long[] seeds;
        public final long[] roots;
        public final String origin;

        Captured(long[] seeds, long[] roots, String origin) {
            this.seeds = seeds;
            this.roots = roots;
            this.origin = origin;
        }
    }

    // ---------------- 纯数学腿（无头单测面） ----------------

    /**
     * 三 double（Perlin 构造序 b,c,d=nextDouble()*256）→ 构造期 user seed。
     * 无解=NO_SEED。nextDouble 位形=((long)next(26)<<27)+next(27)，
     * next(bits) 输出取自推进后状态：out=s'>>>(48-bits)。
     */
    static long recoverSeed(double d1, double d2, double d3) {
        long v1 = mantissa(d1);
        long v2 = mantissa(d2);
        long v3 = mantissa(d3);
        long hi1 = v1 >>> 27;
        long lo1 = v1 & 0x7FFFFFFL;
        long hi2 = v2 >>> 27;
        long lo2 = v2 & 0x7FFFFFFL;
        long hi3 = v3 >>> 27;
        long lo3 = v3 & 0x7FFFFFFL;
        long base = hi1 << 22;
        for (long low = 0; low < (1L << 22); low++) {
            long s1 = base | low;
            long s2 = (s1 * MULT + ADD) & MASK48;
            if ((s2 >>> 21) != lo1) {
                continue;
            }
            long s3 = (s2 * MULT + ADD) & MASK48;
            if ((s3 >>> 22) != hi2) {
                continue;
            }
            long s4 = (s3 * MULT + ADD) & MASK48;
            if ((s4 >>> 21) != lo2) {
                continue;
            }
            long s5 = (s4 * MULT + ADD) & MASK48;
            if ((s5 >>> 22) != hi3) {
                continue;
            }
            long s6 = (s5 * MULT + ADD) & MASK48;
            if ((s6 >>> 21) != lo3) {
                continue;
            }
            long s0 = ((s1 - ADD) * MULINV) & MASK48;
            return s0 ^ MULT; // initialScramble 逆腿：s0=(userSeed^MULT)&MASK48
        }
        return NO_SEED;
    }

    /** d=nextDouble()*256（2 的幂乘除恒精）→ 53 位尾数 m。 */
    private static long mantissa(double d) {
        return (long) ((d / 256.0) * 9007199254740992.0);
    }

    // ---------------- 结构发现腿（零新表槽） ----------------

    /** 从裸 provider（LOSG）走链收集 Perlin[] 数组（确定性名序，身份去重）。 */
    private static List<Object[]> findPerlinArrays(Object provider)
            throws WorldOps.UnsupportedOp {
        if (provider == null) {
            throw new WorldOps.UnsupportedOp("NoiseSeed: provider null");
        }
        List<Object[]> out = new ArrayList<Object[]>();
        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<Object, Boolean>();
        try {
            walk(provider.getClass(), provider, 0, out, seen);
        } catch (IllegalAccessException e) {
            throw new WorldOps.UnsupportedOp("NoiseSeed: field access: " + e);
        }
        if (out.isEmpty()) {
            throw new WorldOps.UnsupportedOp("NoiseSeed: perlin arrays not found under "
                    + provider.getClass().getName());
        }
        Class<?> pc = out.get(0).getClass().getComponentType();
        for (Object[] arr : out) {
            if (arr.getClass().getComponentType() != pc) {
                throw new WorldOps.UnsupportedOp("NoiseSeed: mixed perlin classes: "
                        + pc.getName() + " vs " + arr.getClass().getComponentType().getName());
            }
        }
        return out;
    }

    private static void walk(Class<?> cls, Object obj, int depth, List<Object[]> out,
            IdentityHashMap<Object, Boolean> seen) throws IllegalAccessException {
        if (seen.containsKey(obj)) {
            return; // 环防护（LOSG→CPG→World→LOSG 回边）
        }
        seen.put(obj, Boolean.TRUE);
        for (Field f : sortedInstanceFields(cls)) {
            Class<?> ft = f.getType();
            if (ft.isPrimitive()) {
                continue;
            }
            Object v = f.get(obj);
            if (v == null) {
                continue;
            }
            if (ft.isArray()) {
                if (!ft.getComponentType().isPrimitive()
                        && isPerlinShape(ft.getComponentType())) {
                    out.add((Object[]) v);
                }
                continue;
            }
            Class<?> vc = v.getClass();
            if (depth >= MAX_DEPTH || vc.getName().startsWith("java.")
                    || vc.getName().startsWith("[") || vc.isEnum()) {
                continue;
            }
            walk(vc, v, depth + 1, out, seen);
        }
    }

    /** Perlin 判据：实例 double 字段恰 3 + 声明构造器 (Random)V（§39⑩ 形状钉）。 */
    private static boolean isPerlinShape(Class<?> c) {
        if (doubleFields(c).size() != 3) {
            return false;
        }
        return perlinCtor(c) != null;
    }

    private static Constructor<?> perlinCtor(Class<?> c) {
        try {
            Constructor<?> ctor = c.getDeclaredConstructor(Random.class);
            ctor.setAccessible(true); // era 混淆类=包私有（public 成员≠类可访问，⑧ 实锤）
            return ctor;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /** 实例 double 字段（含超类），名序（=Perlin 构造消费序，§39⑩ 0313 实锤）。 */
    private static List<Field> doubleFields(Class<?> c) {
        List<Field> ds = new ArrayList<Field>();
        for (Field f : sortedInstanceFields(c)) {
            if (f.getType() == double.class) {
                f.setAccessible(true);
                ds.add(f);
            }
        }
        return ds;
    }

    private static List<Field> sortedInstanceFields(Class<?> c) {
        List<Field> fs = new ArrayList<Field>();
        for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    fs.add(f);
                }
            }
        }
        fs.sort(new Comparator<Field>() {
            public int compare(Field a, Field b) {
                int n = a.getName().compareTo(b.getName());
                if (n != 0) {
                    return n;
                }
                return a.getDeclaringClass().getName().compareTo(b.getDeclaringClass().getName());
            }
        });
        return fs;
    }

    // ---------------- capture / replay 主腿（仅游戏线程） ----------------

    /** 裸 LOSG → streams 种子数组 + 形状指纹。形状不符/枚举零命中=UnsupportedOp 响亮。 */
    public static Captured capture(Object provider) throws WorldOps.UnsupportedOp {
        List<Object[]> arrays = findPerlinArrays(provider);
        Class<?> pc = arrays.get(0).getClass().getComponentType();
        List<Field> dfs = doubleFields(pc);
        long[] seeds = new long[count(arrays)];
        int k = 0;
        for (Object[] arr : arrays) {
            for (int i = 0; i < arr.length; i++) {
                Object p = Array.get(arr, i);
                if (p == null) {
                    throw new WorldOps.UnsupportedOp("NoiseSeed: null Perlin at array "
                            + k + " slot " + i);
                }
                try {
                    long s = recoverSeed(dfs.get(0).getDouble(p), dfs.get(1).getDouble(p),
                            dfs.get(2).getDouble(p));
                    if (s == NO_SEED) {
                        throw new WorldOps.UnsupportedOp(
                                "NoiseSeed: 2^22 enumeration miss at Perlin " + k
                                        + " (doubles not from java.util.Random stream)");
                    }
                    seeds[k] = s;
                } catch (IllegalAccessException e) {
                    throw new WorldOps.UnsupportedOp("NoiseSeed: double read: " + e);
                }
                k++;
            }
        }
        // [§86 案一] 根面=各数组首元素（同 seeds 值；HUD 只列根，streams 全量账不变）
        long[] roots = new long[arrays.size()];
        for (int a = 0; a < arrays.size(); a++) {
            roots[a] = seeds[indexOfFirst(arrays, a)];
        }
        return new Captured(seeds, roots, pc.getName());
    }

    private static int indexOfFirst(List<Object[]> arrays, int a) {
        int n = 0;
        for (int i = 0; i < a; i++) {
            n += arrays.get(i).length;
        }
        return n;
    }

    /**
     * 裸 LOSG 上按 streams 原位重建 Perlin 数组元素（三 double+洗牌数组全等）。
     * 形状/计数/指纹不符=Rejected 响亮（宁可不复现不可错复现）。返回替换件数。
     */
    public static int replay(Object provider, long[] seeds, String expectOrigin)
            throws WorldOps.UnsupportedOp, WorldOps.Rejected {
        List<Object[]> arrays = findPerlinArrays(provider);
        Class<?> pc = arrays.get(0).getClass().getComponentType();
        if (expectOrigin != null && !expectOrigin.equals(pc.getName())) {
            throw new WorldOps.Rejected("NoiseSeed: origin mismatch saved=" + expectOrigin
                    + " live=" + pc.getName());
        }
        int total = count(arrays);
        if (total != seeds.length) {
            throw new WorldOps.Rejected("NoiseSeed: stream count " + seeds.length
                    + " != live Perlin count " + total);
        }
        Constructor<?> ctor = perlinCtor(pc);
        if (ctor == null) {
            throw new WorldOps.UnsupportedOp("NoiseSeed: (Random)V ctor gone on " + pc.getName());
        }
        int k = 0;
        for (Object[] arr : arrays) {
            for (int i = 0; i < arr.length; i++) {
                try {
                    arr[i] = ctor.newInstance(new Random(seeds[k++]));
                } catch (Exception e) {
                    Throwable c = e instanceof java.lang.reflect.InvocationTargetException
                            ? e.getCause() : e;
                    throw new WorldOps.UnsupportedOp("NoiseSeed: perlin rebuild: " + c);
                }
            }
        }
        return k;
    }

    private static int count(List<Object[]> arrays) {
        int n = 0;
        for (Object[] a : arrays) {
            n += a.length;
        }
        return n;
    }
}
