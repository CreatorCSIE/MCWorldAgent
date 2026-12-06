// [L-48b] 噪声种子腿无头验收（账本 §39⑩ 数学+结构发现+capture/replay 闭环）：
// 1. 纯数学：recoverSeed 双向往返（Random 流→三 double→seed→新 Random 逐位等），
//    边距种子=0/±1/Long 极值/记账种子；非流 double=NO_SEED 负腿；MULINV 恒等钉。
// 2. 结构发现：伪 LOSG/CPG/Octaves/Perlin 树（字母形制仿 0313，含 java.util.Random
//    字段跳过+Object[] 环数组跳过+回边防护）capture→replay 全等（三 double+洗牌数组）。
// 3. 响亮负腿：无形状 provider=UnsupportedOp；计数不符/指纹不符=Rejected。
// 4. 幂等腿：replay 后 capture 复得同 streams（会话 B 再导出稳定性）。
// 5. [§86 案一] 行面腿：formatSeedRows 纯函数（null/空=回退信号、48bit 掩码无符号、
//    实树行数对榫+值回读恒等）。
package com.mcworldagent.agent;

import java.util.Arrays;
import java.util.Random;

public class NoiseSeedTest {
    static int checks = 0;

    static void ok(boolean c, String n) {
        checks++;
        if (!c) {
            System.out.println("FAIL: " + n);
            throw new RuntimeException("check failed: " + n);
        }
    }

    interface R {
        void run() throws Exception;
    }

    static void throwsOp(String n, Class<?> want, R r) {
        checks++;
        try {
            r.run();
            System.out.println("FAIL(no throw): " + n);
            throw new RuntimeException("expected throw: " + n);
        } catch (Exception e) {
            ok(want.isInstance(e), n + " threw " + e);
        }
    }

    // ---- 伪树（仿 0313 形制：Perlin{int[] a; double b,c,d} 消费序=名序） ----

    public static class FakePerlin {
        int[] a;
        double b, c, d;

        public FakePerlin(Random r) {
            b = r.nextDouble() * 256.0;
            c = r.nextDouble() * 256.0;
            d = r.nextDouble() * 256.0;
            a = new int[512];
            for (int i = 0; i < 512; i++) {
                a[i] = i;
            }
            for (int i = 0; i < 512; i++) {
                int j = r.nextInt(512);
                int t = a[i];
                a[i] = a[j];
                a[j] = t;
            }
        }
    }

    static class FakeOctaves {
        FakePerlin[] a;
        int b;

        FakeOctaves(Random r, int n) {
            b = n;
            a = new FakePerlin[n];
            for (int i = 0; i < n; i++) {
                a[i] = new FakePerlin(r);
            }
        }
    }

    static class FakeCpg {
        Random a;
        Object b; // World 位（本测置 null 即跳）
        FakeOctaves c, d, e, f, g, h;

        FakeCpg(long seed) {
            a = new Random(seed);
            c = new FakeOctaves(a, 16);
            d = new FakeOctaves(a, 8);
            e = new FakeOctaves(a, 4);
            f = new FakeOctaves(a, 4);
            g = new FakeOctaves(a, 2);
            h = new FakeOctaves(a, 1);
        }
    }

    static class FakeLosg {
        FakeCpg a;
        Object[] b = new Object[1024]; // 环数组位（组件非 Perlin 形=跳过）

        FakeLosg(long seed) {
            a = new FakeCpg(seed);
        }
    }

    /** 回边防护形：CPG.b→LOSG（LOSG→CPG→LOSG 环），walk 不得死循环/重复收集。 */
    static class CyclicLosg extends FakeLosg {
        CyclicLosg(long seed) {
            super(seed);
            a.b = this;
        }
    }

    public static void main(String[] args) throws Exception {
        // ---- 1. MULINV 恒等钉 ----
        ok(((NoiseSeed.MULT * NoiseSeed.MULINV) & NoiseSeed.MASK48) == 1L,
                "MULINV identity");

        // ---- 2. recoverSeed 双向往返 ----
        long[] edges = {0L, 1L, -1L, Long.MAX_VALUE, Long.MIN_VALUE, 20261201L};
        Random mr = new Random(48);
        long[] all = new long[edges.length + 58];
        System.arraycopy(edges, 0, all, 0, edges.length);
        for (int i = 0; i < 58; i++) {
            all[edges.length + i] = mr.nextLong();
        }
        for (long seed : all) {
            Random r = new Random(seed);
            double d1 = r.nextDouble() * 256.0;
            double d2 = r.nextDouble() * 256.0;
            double d3 = r.nextDouble() * 256.0;
            long got = NoiseSeed.recoverSeed(d1, d2, d3);
            ok(got != NoiseSeed.NO_SEED, "recover hit seed=" + seed);
            Random r2 = new Random(got);
            ok(Double.doubleToLongBits(r2.nextDouble() * 256.0)
                    == Double.doubleToLongBits(d1), "d1 stream seed=" + seed);
            ok(Double.doubleToLongBits(r2.nextDouble() * 256.0)
                    == Double.doubleToLongBits(d2), "d2 stream seed=" + seed);
            ok(Double.doubleToLongBits(r2.nextDouble() * 256.0)
                    == Double.doubleToLongBits(d3), "d3 stream seed=" + seed);
        }
        // ---- 3. 非流 double 负腿 ----
        ok(NoiseSeed.recoverSeed(0.1, 0.2, 0.3) == NoiseSeed.NO_SEED, "non-stream NO_SEED");

        // ---- 4. 伪树 capture/replay 闭环 ----
        FakeLosg a1 = new FakeLosg(20261201L);
        NoiseSeed.Captured cap = NoiseSeed.capture(a1);
        ok(cap.seeds.length == 35, "streams count 35, got " + cap.seeds.length);
        ok(cap.origin.equals(FakePerlin.class.getName()), "origin=" + cap.origin);
        FakeLosg a2 = new FakeLosg(777L); // 异种子=形状同、值不同
        int n = NoiseSeed.replay(a2, cap.seeds, cap.origin);
        ok(n == 35, "replayed 35, got " + n);
        FakePerlin[][] pa = {a1.a.c.a, a1.a.d.a, a1.a.e.a, a1.a.f.a, a1.a.g.a, a1.a.h.a};
        FakePerlin[][] pb = {a2.a.c.a, a2.a.d.a, a2.a.e.a, a2.a.f.a, a2.a.g.a, a2.a.h.a};
        for (int t = 0; t < pa.length; t++) {
            for (int i = 0; i < pa[t].length; i++) {
                FakePerlin x = pa[t][i], y = pb[t][i];
                ok(x != y, "slot replaced t" + t + " i" + i);
                ok(Double.doubleToLongBits(x.b) == Double.doubleToLongBits(y.b)
                        && Double.doubleToLongBits(x.c) == Double.doubleToLongBits(y.c)
                        && Double.doubleToLongBits(x.d) == Double.doubleToLongBits(y.d)
                        && Arrays.equals(x.a, y.a), "perlin bit-equal t" + t + " i" + i);
            }
        }
        // ---- 5. 幂等腿：replay 后再 capture=同 streams ----
        NoiseSeed.Captured cap2 = NoiseSeed.capture(a2);
        ok(Arrays.equals(cap.seeds, cap2.seeds), "capture idempotent after replay");

        // ---- 6. 回边防护 ----
        CyclicLosg a3 = new CyclicLosg(123L);
        NoiseSeed.Captured cap3 = NoiseSeed.capture(a3);
        ok(cap3.seeds.length == 35, "cyclic walk count 35, got " + cap3.seeds.length);

        // ---- 7. 响亮负腿 ----
        throwsOp("no-shape provider", WorldOps.UnsupportedOp.class,
                new R() {
                    public void run() throws Exception {
                        NoiseSeed.capture(new Object());
                    }
                });
        throwsOp("count mismatch", WorldOps.Rejected.class,
                new R() {
                    public void run() throws Exception {
                        NoiseSeed.replay(new FakeLosg(1L), Arrays.copyOf(cap.seeds, 3), cap.origin);
                    }
                });
        throwsOp("origin mismatch", WorldOps.Rejected.class,
                new R() {
                    public void run() throws Exception {
                        NoiseSeed.replay(new FakeLosg(1L), cap.seeds, "net.minecraft.a.a.c.a.a");
                    }
                });

        // ---- 8. [§86 案一] 行面格式化纯函数腿（WorldOps.formatSeedRows） ----
        ok(WorldOps.formatSeedRows(null) == null, "rows null seed");
        ok(WorldOps.formatSeedRows(new long[0]) == null, "rows empty seed (0227 回退信号)");
        String[] r2 = WorldOps.formatSeedRows(new long[]{5L, -7L});
        ok(r2 != null && r2.length == 2, "rows count 2");
        ok(r2[0].equals("5"), "row1=" + r2[0]);
        // -7 & MASK48 = 2^48−7（无符号显示，与 noiseSeedInfo seeds[0] 同口径）
        ok(r2[1].equals("281474976710649"), "row2=" + r2[1]);
        String[] r1 = WorldOps.formatSeedRows(new long[]{0x123456789ABCDEFL});
        ok(r1[0].equals(Long.toUnsignedString(0x123456789ABCDEFL & NoiseSeed.MASK48)),
                "row mask 48bit: " + r1[0]);
        // 实树对榫：capture → 行数=噪声构造器根数（假树 6 数组=6 根 < streams 35）、
        // 首行值=seeds[0] 掩码无符号（回读恒等）
        ok(cap.roots.length == 6 && cap.roots.length < cap.seeds.length,
                "roots 6 < streams " + cap.seeds.length);
        String[] rTree = WorldOps.formatSeedRows(cap.roots);
        ok(rTree != null && rTree.length == cap.roots.length, "tree rows=" + cap.roots.length);
        ok(Long.parseUnsignedLong(rTree[0]) == (cap.seeds[0] & NoiseSeed.MASK48),
                "tree row0 value roundtrip");

        System.out.println("NoiseSeedTest GREEN checks=" + checks);
    }
}
