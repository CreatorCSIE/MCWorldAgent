package com.mcworldagent.agent;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

/**
 * [GateFix 批（账本 §117④⑤）] WORLD_GATE_BYPASS 实 jar 织入台架：
 * 真 jar client/d 字节 → Transformers 织入（同方法 LOAD_WORLD+GATE 双钩链=
 * 链式包裹回归门，旧形取首匹配会吞第二钩）→ 注入体形制核验（前缀
 * ALOAD_0/ALOAD_1/PUTFIELD(mcWorldF, World) 零回调）→ 原体指令序全保留
 * （subsequence 等值）→ parent-last define+link（HotSpot 链接期类校验=
 * old verifier 合法性实证）。
 * args: versionId jarPath（件名=registry id 件，SHA1 对榫在登记表腿已核）。
 */
public final class InjectGateTest {

    private static int checks;
    private static int fails;

    private static void ok(boolean cond, String name) {
        checks++;
        if (!cond) {
            fails++;
            System.out.println("FAIL " + name);
        }
    }

    /** parent-last：client/d 用织入字节定义，其余委托 jar loader（父链解析）。 */
    static final class Loader extends ClassLoader {
        private final String mine;
        private final byte[] bytes;

        Loader(ClassLoader parent, String dotted, byte[] bytes) {
            super(parent);
            this.mine = dotted;
            this.bytes = bytes;
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.equals(mine)) {
                Class<?> c = defineClass(name, bytes, 0, bytes.length);
                if (resolve) {
                    resolveClass(c);
                }
                return c;
            }
            return super.loadClass(name, resolve);
        }
    }

    /** 指令序列转写器（形制对榫用最小充分面：操作数入签名）。 */
    static final class Sniffer extends ClassVisitor {
        final List<String> ins = new ArrayList<String>();
        private final String name;
        private final String desc;

        Sniffer(String name, String desc) {
            super(Opcodes.ASM9);
            this.name = name;
            this.desc = desc;
        }

        @Override
        public MethodVisitor visitMethod(int access, String n, String d,
                                         String sig, String[] ex) {
            if (!name.equals(n) || !desc.equals(d)) {
                return null;
            }
            return new MethodVisitor(Opcodes.ASM9) {
                @Override
                public void visitInsn(int op) {
                    ins.add("I" + op);
                }

                @Override
                public void visitVarInsn(int op, int v) {
                    ins.add("V" + op + ":" + v);
                }

                @Override
                public void visitTypeInsn(int op, String t) {
                    ins.add("T" + op + ":" + t);
                }

                @Override
                public void visitFieldInsn(int op, String o, String n2, String d2) {
                    ins.add("F" + op + ":" + o + "." + n2 + ":" + d2);
                }

                @Override
                public void visitMethodInsn(int op, String o, String n2, String d2, boolean itf) {
                    ins.add("M" + op + ":" + o + "." + n2 + ":" + d2);
                }

                @Override
                public void visitLdcInsn(Object cst) {
                    ins.add("L:" + cst);
                }

                @Override
                public void visitJumpInsn(int op, Label l) {
                    ins.add("J" + op);
                }

                @Override
                public void visitLabel(Label l) {
                    ins.add("@");
                }

                @Override
                public void visitIntInsn(int op, int arg) {
                    ins.add("N" + op + ":" + arg);
                }

                @Override
                public void visitIincInsn(int v, int a) {
                    ins.add("Q" + v + ":" + a);
                }

                @Override
                public void visitInvokeDynamicInsn(String n2, String d2,
                        org.objectweb.asm.Handle b, Object... args) {
                    ins.add("D:" + n2 + ":" + d2);
                }

                @Override
                public void visitLookupSwitchInsn(org.objectweb.asm.Label d2, int[] ks,
                        org.objectweb.asm.Label[] ls) {
                    ins.add("SW");
                }

                @Override
                public void visitTableSwitchInsn(int min, int max, org.objectweb.asm.Label d,
                        org.objectweb.asm.Label... ls) {
                    ins.add("SW");
                }

                @Override
                public void visitMultiANewArrayInsn(String d2, int dims) {
                    ins.add("A" + d2 + ":" + dims);
                }

                @Override
                public void visitTryCatchBlock(org.objectweb.asm.Label s, org.objectweb.asm.Label e,
                        org.objectweb.asm.Label h, String t) {
                    ins.add("TRY:" + t);
                }

                @Override
                public void visitFrame(int t, int n0, Object[] a0, int n1, Object[] a1) {
                    ins.add("FR");
                }
            };
        }
    }

    private static List<String> sniff(byte[] bytes, String name, String desc) {
        Sniffer s = new Sniffer(name, desc);
        new ClassReader(bytes).accept(s, 0);
        return s.ins;
    }

    private static int indexOf(List<String> l, String key, int from) {
        for (int i = from; i < l.size(); i++) {
            if (((String) l.get(i)).startsWith(key)) {
                return i;
            }
        }
        return -1;
    }

    public static void main(String[] args) throws Exception {
        String ver = args[0];
        String jarPath = args[1];
        VersionRegistry.activate(ver);
        HookTargets.activate(ver);
        VersionTable t = VersionRegistry.current();
        ok(ver.equals(t.versionId), ver + " activate");
        // 戒律 2.1-2：件用作取证前先对榫 registry jarSha1（扩全 24 件后逐件门）
        String sha = sha1(jarPath);
        ok(t.jarSha1 != null && t.jarSha1.equalsIgnoreCase(sha),
                ver + " jar SHA1 tie-out got=" + sha + " want=" + t.jarSha1);
        String gate = t.hookSpecs.get("WORLD_GATE_BYPASS");
        ok(gate != null, ver + " gate hook in table");
        if (gate == null) {
            System.exit(1);
        }
        String[] p = gate.split("\\|");
        String cls = p[0];
        String mth = p[1];
        String desc = p[2];
        String worldCls = desc.substring(1, desc.length() - 3);
        String dotted = cls.replace('/', '.');

        // 钩组面：client/d 同类三钩（RUN_TICK+LOAD_WORLD+GATE），GATE=PREFIX_INSTALL+gateField
        HookTargets.Target[] ts = HookTargets.forClass(cls);
        HookTargets.Target gt = null;
        HookTargets.Target lt = null;
        for (int i = 0; i < ts.length; i++) {
            if (HookTargets.WORLD_GATE_BYPASS.equals(ts[i].hookId)) {
                gt = ts[i];
            }
            if (HookTargets.LOAD_WORLD.equals(ts[i].hookId)) {
                lt = ts[i];
            }
        }
        ok(gt != null && gt.injectMode == HookTargets.PREFIX_INSTALL
                && t.mcWorldF.equals(gt.gateField) && gt.desc.equals(desc),
                ver + " GATE target PREFIX_INSTALL+gateField=" + t.mcWorldF);
        ok(lt != null && lt.methodName.equals(gt.methodName) && lt.desc.equals(gt.desc),
                ver + " LOAD_WORLD+GATE 同法共存（链式包裹前提）");

        URLClassLoader cl = new URLClassLoader(
                new URL[]{new java.io.File(jarPath).toURI().toURL()},
                InjectGateTest.class.getClassLoader());
        byte[] orig = read(cl, dotted);
        ok(orig != null, ver + " client/d bytes present");
        if (orig == null) {
            System.exit(1);
        }
        List<String> before = sniff(orig, mth, desc);
        ok(before.size() > 0, ver + " setLevel 原体在位");

        Transformers tf = new Transformers();
        StringWriter tlog = new StringWriter();
        Field tl = MCWorldAgent.class.getDeclaredField("transformLog");
        tl.setAccessible(true);
        Object prevT = tl.get(null);
        byte[] out;
        try {
            tl.set(null, new PrintWriter(tlog, true));
            out = tf.transform(cl, cls, null, null, orig);
        } finally {
            tl.set(null, prevT);
        }
        ok(out != null, ver + " transform returned bytes");
        String log = tlog.toString();
        ok(!log.contains("UNSUPPORTED"), ver + " no UNSUPPORTED: " + log.trim());
        ok(log.contains("PREFIXED json:" + ver + ":WORLD_GATE_BYPASS"),
                ver + " PREFIXED logged");
        ok(log.contains("HOOKED json:" + ver + ":LOAD_WORLD"),
                ver + " LOAD_WORLD HOOKED 未被链吞");
        if (out == null) {
            System.exit(1);
        }

        // 注入体形制：前缀=ALOAD_1+INVOKESTATIC onWorldLoaded（内层 LOAD_WORLD 先发射）
        // + ALOAD_0/ALOAD_1/PUTFIELD(cls, gateField, worldCls)（外层 GATE），原体序全保留。
        List<String> after = sniff(out, mth, desc);
        // TRY 异常表段（ClassReader 恒先于指令发射，织入后仍居首）条数对榫
        int tryN = 0;
        while (tryN < before.size() && ((String) before.get(tryN)).startsWith("TRY:")) {
            tryN++;
        }
        int aTryN = 0;
        while (aTryN < after.size() && ((String) after.get(aTryN)).startsWith("TRY:")) {
            aTryN++;
        }
        ok(aTryN == tryN && after.subList(0, tryN).equals(before.subList(0, tryN)),
                ver + " 异常表不变 (" + tryN + " 段)");
        // 前缀序=[TRY]* [V25:1][M184 onWorldLoaded]（内层 LOAD_WORLD ENTRY 先发射）
        // + [V25:0][V25:1][F181 PUTFIELD]（外层 GATE；PUTFIELD=181，worldCls 已含 L 前缀）
        int i1 = indexOf(after, "V25:1", aTryN);
        int i2 = indexOf(after, "M184:com/mcworldagent/agent/MCAHooks.onWorldLoaded", aTryN);
        int i3 = indexOf(after, "F181:" + cls + "." + t.mcWorldF + ":" + worldCls + ";", aTryN);
        ok(i1 == aTryN, ver + " 前缀 ALOAD_1 落位 " + i1);
        ok(i2 == i1 + 1, ver + " 前缀 onWorldLoaded 紧随 " + i2);
        ok("V25:0".equals(after.get(i2 + 1)), ver + " GATE 段首 ALOAD_0");
        ok("V25:1".equals(after.get(i2 + 2)), ver + " GATE 段次 ALOAD_1");
        ok(i3 == i2 + 3, ver + " 前缀 PUTFIELD " + t.mcWorldF + ":" + worldCls + " 落位 " + i3);
        List<String> stripped = after.subList(i3 + 1, after.size());
        List<String> bIns = before.subList(tryN, before.size());
        ok(stripped.equals(bIns), ver + " 原体指令序全保留 (" + bIns.size() + " 条)");

        // 链接期类校验（HotSpot 对 v49 走 old verifier 路径=织入字节可载实证）
        Loader l = new Loader(cl, dotted, out);
        try {
            Class<?> c = Class.forName(dotted, false, l);
            ok(c != null, ver + " woven class links");
        } catch (Throwable v) {
            ok(false, ver + " link/verify failed: " + v);
        }
        cl.close();
        System.out.println((fails == 0 ? "PASS" : "FAIL") + " InjectGateTest(" + ver
                + ") checks=" + checks + " fails=" + fails);
        System.exit(fails == 0 ? 0 : 1);
    }

    private static String sha1(String path) throws Exception {
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-1");
        byte[] b = java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(path));
        StringBuilder sb = new StringBuilder();
        for (byte x : md.digest(b)) {
            sb.append(String.format("%02x", x));
        }
        return sb.toString();
    }

    private static byte[] read(ClassLoader cl, String name) throws Exception {
        InputStream in = cl.getResourceAsStream(name.replace('.', '/') + ".class");
        if (in == null) {
            return null;
        }
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
            }
            return bo.toByteArray();
        } finally {
            in.close();
        }
    }
}
