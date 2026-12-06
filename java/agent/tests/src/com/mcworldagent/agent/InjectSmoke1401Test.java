// [b1.4_01 转正批 2026-11-28] 仿 InjectSmoke1501Test（活体批前置无头验收）
package com.mcworldagent.agent;

import java.io.File;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * b1.4_01 四项钩实形注入冒烟（TARGETS_1401 全中，活体批转正 2026-11-28）：
 * - 实形 eb（a2out1401/eb.class 真字节）：save-world **a(ZLtw;)V 双参实体**
 *   0x0001 ENTRY 命中——断代带与 1501 同形（无 1 参包装；tw null 守卫
 *   @14/@30；ILOAD 1 直读布尔参，indirect 观察位=实参）；WORLD_CTOR 省略
 *   （eb 构造族=(dj,String,Z) 系，dir 面走 cmd=，capturedSaveDir 恒 null=
 *   降级面自证）；
 * - 实形 Minecraft（ASM 合成）：load-world a(Leb;Ljava/lang/String;Lfm;)V
 *   3 参实体（判决 B 同 173/1501：2 参壳 aconst_null 委托超集恰中 1 证；
 *   theWorld=e 同 1501 字母）+ run-tick **j()V**（⚠️173/181/pre2=k 断代
 *   同 1501 字母——j→k 翻面下界=b1.6）；
 * - 实形 qv（a2out1401/qv.class）：hud-render a(FZII)V 0x0001 EXIT 命中
 *   （1501 tl→1401 qv 断代；≥a1.2.3 边界线=XYZ 注入免做，onHud 观测单点）。
 * parent-last Loader 隔离假件闭包（全量灌入 a2out1401 裸类再覆写 woven）。
 * 跨组隔离：1401 激活期 1501/16/173/181/pre2 字母（et/tl/fb/si/gh/gq/fd/
 * rv/ti/uq/abj/adm）零钩；1501/173 激活期 eb/qv/fm/tw 零钩（配方不串代；
 * ⚠️ 撞车位件 rj/gb/fg/iy/rg/jj 不参与钩面，无串扰源）。
 */
public class InjectSmoke1401Test {

    static int checks = 0;

    static void ok(boolean c, String msg) {
        checks++;
        if (!c) {
            throw new AssertionError(msg);
        }
    }

    static class Loader extends ClassLoader {
        private final Map<String, byte[]> bytes = new HashMap<String, byte[]>();
        private final Map<String, Class<?>> done = new HashMap<String, Class<?>>();

        Loader(ClassLoader parent) {
            super(parent);
        }

        void put(String name, byte[] b) {
            bytes.put(name, b);
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            Class<?> c = findLoadedClass(name);
            if (c == null && done.containsKey(name)) {
                c = (Class<?>) done.get(name);
            }
            if (c == null) {
                byte[] b = (byte[]) bytes.get(name);
                if (b != null) {
                    c = defineClass(name, b, 0, b.length);
                    done.put(name, c);
                } else {
                    return super.loadClass(name, resolve);
                }
            }
            if (resolve) {
                resolveClass(c);
            }
            return c;
        }
    }

    static HookTargets.Target find(HookTargets.Target[] ts, String hookId) {
        for (int i = 0; i < ts.length; i++) {
            if (hookId.equals(ts[i].hookId)) {
                return ts[i];
            }
        }
        return null;
    }

    static byte[] readTmp(String rel) throws Exception {
        return java.nio.file.Files.readAllBytes(
                new File(System.getProperty("java.io.tmpdir"), "mcaut\\tests-out\\" + rel).toPath());
    }

    static int countSub(String s, String sub) {
        int n = 0, i = 0;
        while ((i = s.indexOf(sub, i)) >= 0) {
            n++;
            i += sub.length();
        }
        return n;
    }

    /**
     * ASM 合成 1401 主类真形：e:L eb;（theWorld=e 同 1501 字母，16=f 断代）+
     * a(Leb;Ljava/lang/String;Lfm;)V 3 参实体（putfield e；fm=EntityPlayer）+
     * a(Leb;Ljava/lang/String;)V 2 参委托壳（ACONST_NULL→INVOKEVIRTUAL 3 参，
     * 实形 mc_c@3 对榫）+ j()V runTick（⚠️ 非 173 的 k）。
     * [§89 拆列表腿] 豁免只免 XYZ 行，onHud 链照常解析：h/p/y 系字段以合成形件
     * （mchudpl/mchudft/mchudst，先灌 map 再链 Minecraft，链接期解析安全）补形；
     * 门布尔默认 false=门关→HUD_RENDER #N (gate-closed) 观测零绘制。链字母
     * h/p/y/A 真值另由 A2Table1401Test 钉表覆盖。
     */
    static byte[] asmMinecraft1401() {
        org.objectweb.asm.ClassWriter cw =
                new org.objectweb.asm.ClassWriter(org.objectweb.asm.ClassWriter.COMPUTE_MAXS);
        cw.visit(org.objectweb.asm.Opcodes.V1_8, org.objectweb.asm.Opcodes.ACC_PUBLIC,
                "net/minecraft/client/Minecraft", null, "java/lang/Object", null);
        cw.visitField(org.objectweb.asm.Opcodes.ACC_PUBLIC, "e", "Leb;", null, null).visitEnd();
        // [§89] onHud 链三形件字段（字母=JSON ops 实钉 h/p/y；门 A=showDebugInfo）
        cw.visitField(org.objectweb.asm.Opcodes.ACC_PUBLIC, "h", "Lmchudpl;", null, null).visitEnd();
        cw.visitField(org.objectweb.asm.Opcodes.ACC_PUBLIC, "p", "Lmchudft;", null, null).visitEnd();
        cw.visitField(org.objectweb.asm.Opcodes.ACC_PUBLIC, "y", "Lmchudst;", null, null).visitEnd();
        org.objectweb.asm.MethodVisitor mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC,
                "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL,
                "java/lang/Object", "<init>", "()V", false);
        // settings 实例必须就位：门关读点 hudSettingsF.get(mc) 不可 null
        mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
        mv.visitTypeInsn(org.objectweb.asm.Opcodes.NEW, "mchudst");
        mv.visitInsn(org.objectweb.asm.Opcodes.DUP);
        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL,
                "mchudst", "<init>", "()V", false);
        mv.visitFieldInsn(org.objectweb.asm.Opcodes.PUTFIELD,
                "net/minecraft/client/Minecraft", "y", "Lmchudst;");
        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();
        // 3 参实体（钩目标）：putfield e=theWorld
        mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC,
                "a", "(Leb;Ljava/lang/String;Lfm;)V", null, null);
        mv.visitCode();
        mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
        mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 1);
        mv.visitFieldInsn(org.objectweb.asm.Opcodes.PUTFIELD,
                "net/minecraft/client/Minecraft", "e", "Leb;");
        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
        mv.visitMaxs(2, 4);
        mv.visitEnd();
        // 2 参委托壳（不钩）：a(world, msg) → a(world, msg, null)
        mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC,
                "a", "(Leb;Ljava/lang/String;)V", null, null);
        mv.visitCode();
        mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
        mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 1);
        mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 2);
        mv.visitInsn(org.objectweb.asm.Opcodes.ACONST_NULL);
        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKEVIRTUAL,
                "net/minecraft/client/Minecraft", "a", "(Leb;Ljava/lang/String;Lfm;)V", false);
        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
        mv.visitMaxs(4, 3);
        mv.visitEnd();
        mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC, "j", "()V", null, null);
        mv.visitCode();
        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
        mv.visitMaxs(0, 1);
        mv.visitEnd();
        cw.visitEnd();
        return cw.toByteArray();
    }

    /** [§89 拆列表腿] HUD 链形件三合成（先灌 map 再链 Minecraft）：
     *  player 类三 double pos（字母=JSON ops.posXF/Y/Z=aJ/aK/aL）。 */
    static byte[] asmHudPlayer(String x, String y, String z) {
        org.objectweb.asm.ClassWriter cw =
                new org.objectweb.asm.ClassWriter(org.objectweb.asm.ClassWriter.COMPUTE_MAXS);
        cw.visit(org.objectweb.asm.Opcodes.V1_8, org.objectweb.asm.Opcodes.ACC_PUBLIC,
                "mchudpl", null, "java/lang/Object", null);
        cw.visitField(org.objectweb.asm.Opcodes.ACC_PUBLIC, x, "D", null, null).visitEnd();
        cw.visitField(org.objectweb.asm.Opcodes.ACC_PUBLIC, y, "D", null, null).visitEnd();
        cw.visitField(org.objectweb.asm.Opcodes.ACC_PUBLIC, z, "D", null, null).visitEnd();
        org.objectweb.asm.MethodVisitor mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC,
                "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL,
                "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();
        cw.visitEnd();
        return cw.toByteArray();
    }

    /** font 类形：声明 public void a(String,III)V（drawStringWithShadow 全代同字母）。 */
    static byte[] asmHudFont() {
        org.objectweb.asm.ClassWriter cw =
                new org.objectweb.asm.ClassWriter(org.objectweb.asm.ClassWriter.COMPUTE_MAXS);
        cw.visit(org.objectweb.asm.Opcodes.V1_8, org.objectweb.asm.Opcodes.ACC_PUBLIC,
                "mchudft", null, "java/lang/Object", null);
        org.objectweb.asm.MethodVisitor mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC,
                "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL,
                "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();
        mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC, "a",
                "(Ljava/lang/String;III)V", null, null);
        mv.visitCode();
        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
        mv.visitMaxs(1, 5);
        mv.visitEnd();
        cw.visitEnd();
        return cw.toByteArray();
    }

    /** settings 类形：门布尔字段（字母=JSON ops.hudDebugGateF=A，默认 false=门关）。 */
    static byte[] asmHudSettings(String gateF) {
        org.objectweb.asm.ClassWriter cw =
                new org.objectweb.asm.ClassWriter(org.objectweb.asm.ClassWriter.COMPUTE_MAXS);
        cw.visit(org.objectweb.asm.Opcodes.V1_8, org.objectweb.asm.Opcodes.ACC_PUBLIC,
                "mchudst", null, "java/lang/Object", null);
        cw.visitField(org.objectweb.asm.Opcodes.ACC_PUBLIC, gateF, "Z", null, null).visitEnd();
        org.objectweb.asm.MethodVisitor mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC,
                "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL,
                "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();
        cw.visitEnd();
        return cw.toByteArray();
    }

    public static void main(String[] a) throws Exception {
        // ---- 1. TARGETS_1401 结构：四钩全 0x0001 public ----
        VersionRegistry.activate("b1.4_01");
        HookTargets.activate("b1.4_01");
        HookTargets.Target[] w01 = HookTargets.forClass("eb");
        ok(w01.length == 1, "1401 World 1 target（SAVE_WORLD；WORLD_CTOR (dj,String,Z) 构造断代省略）got " + w01.length);
        HookTargets.Target sw = find(w01, HookTargets.SAVE_WORLD);
        ok(sw != null && "a".equals(sw.methodName) && "(ZLtw;)V".equals(sw.desc)
                && sw.access == 0x0001 && sw.expectedHits == 1 && sw.injectMode == HookTargets.ENTRY,
                "save-world a(ZLtw;)V 0x0001 ENTRY（双参实体=断代带同 1501 形）");
        ok(find(w01, HookTargets.WORLD_CTOR) == null, "no world-ctor target");
        HookTargets.Target[] m01 = HookTargets.forClass("net/minecraft/client/Minecraft");
        ok(m01.length == 2, "1401 Minecraft 2 targets");
        HookTargets.Target lw = find(m01, HookTargets.LOAD_WORLD);
        HookTargets.Target rt = find(m01, HookTargets.RUN_TICK);
        ok(lw != null && "a".equals(lw.methodName) && "(Leb;Ljava/lang/String;Lfm;)V".equals(lw.desc)
                && lw.access == 0x0001 && lw.expectedHits == 1 && lw.injectMode == HookTargets.EXIT,
                "load-world a(Leb;String;fm)V 0x0001 EXIT（判决 B：2 参壳委托超集）");
        ok(rt != null && "j".equals(rt.methodName) && "()V".equals(rt.desc)
                && rt.access == 0x0001 && rt.injectMode == HookTargets.ENTRY,
                "run-tick j()V 0x0001 ENTRY（⚠️173/181/pre2=k 断代同 1501——本组必须 j）");
        HookTargets.Target[] hud01 = HookTargets.forClass("qv");
        ok(hud01.length == 1 && HookTargets.HUD_RENDER.equals(hud01[0].hookId)
                && "a".equals(hud01[0].methodName) && "(FZII)V".equals(hud01[0].desc)
                && hud01[0].access == 0x0001 && hud01[0].injectMode == HookTargets.EXIT,
                "1401 HUD qv.a(FZII)V 0x0001 EXIT（1501 tl→1401 qv 断代）");
        // 跨组隔离：1401 激活期——1501/16/173/181/pre2 字母零钩
        ok(HookTargets.forClass("et").length == 0 && HookTargets.forClass("tl").length == 0
                && HookTargets.forClass("gh").length == 0 && HookTargets.forClass("wr").length == 0
                && HookTargets.forClass("fb").length == 0 && HookTargets.forClass("gq").length == 0
                && HookTargets.forClass("fd").length == 0 && HookTargets.forClass("uq").length == 0
                && HookTargets.forClass("rv").length == 0 && HookTargets.forClass("ti").length == 0
                && HookTargets.forClass("abj").length == 0 && HookTargets.forClass("adm").length == 0,
                "1401 组：1501/16/173/181/pre2 字母零钩");
        HookTargets.activate("b1.5_01");
        ok(HookTargets.forClass("eb").length == 0 && HookTargets.forClass("qv").length == 0
                && HookTargets.forClass("fm").length == 0 && HookTargets.forClass("tw").length == 0,
                "1501 组：1401 字母零钩");
        HookTargets.activate("b1.7.3");
        ok(HookTargets.forClass("eb").length == 0 && HookTargets.forClass("qv").length == 0,
                "173 组：1401 字母零钩");
        VersionRegistry.activate("b1.4_01");
        HookTargets.activate("b1.4_01");

        // ---- 2. 织入 eb：save-world ENTRY ILOAD 1 双参实体钩恰中 ----
        byte[] rawEb = readTmp("a2out1401\\eb.class");
        MCAHooks.noFirstBrick = true;
        MCAHooks.capturedWorld = null;
        MCAHooks.capturedSaveDir = null;
        java.io.StringWriter swr1 = new java.io.StringWriter();
        MCAHooks.out = new java.io.PrintWriter(swr1);
        java.lang.reflect.Field scf = MCAHooks.class.getDeclaredField("SAVE_CALLS");
        scf.setAccessible(true);
        java.util.concurrent.atomic.AtomicInteger saveCalls =
                (java.util.concurrent.atomic.AtomicInteger) scf.get(null);
        int hooksBefore = saveCalls.get();
        byte[] wovenEb = new Transformers().transform(null, "eb", null, null, rawEb);
        ok(wovenEb != null, "eb transformed");
        ok(wovenEb.length > rawEb.length, "eb bytes grew");

        Loader l = new Loader(InjectSmoke1401Test.class.getClassLoader());
        File[] cls = new File(System.getProperty("java.io.tmpdir"),
                "mcaut\\tests-out\\a2out1401").listFiles();
        for (int i = 0; i < cls.length; i++) {
            String n = cls[i].getName();
            if (n.endsWith(".class")) {
                l.put(n.substring(0, n.length() - 6),
                        java.nio.file.Files.readAllBytes(cls[i].toPath()));
            }
        }
        l.put("eb", wovenEb);
        Class<?> c = l.loadClass("eb");
        Object world = c.getConstructor().newInstance();
        ok(MCAHooks.capturedSaveDir == null, "无 world-ctor 钩：dir 不捕获（(dj,String,Z) 构造断代降级面自证）");
        Class<?> twC = l.loadClass("tw");
        Method save = c.getMethod("a", boolean.class, twC);
        ok(saveCalls.get() == hooksBefore, "no calls yet");
        Object ret = save.invoke(world, Boolean.FALSE, (Object) null);
        MCAHooks.out.flush();
        String logged = swr1.toString();
        ok(MCAHooks.capturedWorld == world, "onSaveWorld captured world");
        ok(logged.contains("SAVE_WORLD") && logged.contains("indirect=false"),
                "ILOAD 1 直读布尔参=false（双参实体形态），log=" + logged.trim());
        ok(saveCalls.get() == hooksBefore + 1, "SAVE_CALLS++（单钩恰中 1）");
        ok(((Integer) c.getField("saveCalls").get(world)) == 1, "实体本体跑过 saveCalls=1");
        ok(ret == null, "(ZLtw;)V void 形（入口注入不动返回值）");
        Object prog = Proxy.newProxyInstance(l, new Class[] { twC }, new InvocationHandler() {
            public Object invoke(Object p, Method m, Object[] args) {
                return null;
            }
        });
        save.invoke(world, Boolean.TRUE, prog);
        MCAHooks.out.flush();
        ok(((Integer) c.getField("saveCalls").get(world)) == 2, "非空 tw：saveCalls=2");
        ok(saveCalls.get() == hooksBefore + 2, "双参实体钩每次调用恒触发 SAVE_CALLS+2");
        ok(swr1.toString().contains("indirect=true"), "indirect=true 观察位对榫");

        // ---- 3. 织入 Minecraft（ASM 实形）：LOAD_WORLD + RUN_TICK(j 形) 双中 ----
        byte[] rawMc = asmMinecraft1401();
        byte[] wovenMc = new Transformers().transform(null, "net/minecraft/client/Minecraft", null, null, rawMc);
        ok(wovenMc != null, "Minecraft transformed");
        ok(wovenMc.length > rawMc.length, "Minecraft bytes grew");
        // [§89] HUD 链形件先灌 map（Minecraft 链接期解析字段描述符）
        l.put("mchudpl", asmHudPlayer("aJ", "aK", "aL"));
        l.put("mchudft", asmHudFont());
        l.put("mchudst", asmHudSettings("A"));
        l.put("net.minecraft.client.Minecraft", wovenMc);
        Class<?> mcC = l.loadClass("net.minecraft.client.Minecraft");
        Object mc = mcC.getConstructor().newInstance();
        long t0 = MCAHooks.tickCount();
        Method loadWorld3 = null;
        Method[] ms = mcC.getMethods();
        for (int i = 0; i < ms.length; i++) {
            if ("a".equals(ms[i].getName()) && ms[i].getParameterTypes().length == 3) {
                loadWorld3 = ms[i];
            }
        }
        ok(loadWorld3 != null, "3 参 changeWorld a(Leb;String;fm)V 实形在（钩目标）");
        loadWorld3.invoke(mc, world, "W1401", null);
        MCAHooks.out.flush();
        String logged2 = swr1.toString();
        ok(logged2.contains("WORLD_LOADED"), "LOAD_WORLD 3 参钩回调，log=" + logged2.trim());
        ok(MCAHooks.capturedWorld == world, "LOAD_WORLD 捕获同一 world（无换 world）");
        ok(mcC.getField("e").get(mc) == world, "changeWorld 本体 putfield e 对榫（theWorld=e 同 1501）");
        int wlBefore = countSub(logged2, "WORLD_LOADED");
        Method loadWorld2 = mcC.getMethod("a", c, String.class);
        loadWorld2.invoke(mc, world, "W1401");
        MCAHooks.out.flush();
        logged2 = swr1.toString();
        ok(countSub(logged2, "WORLD_LOADED") == wlBefore + 1,
                "2 参委托→3 参恰中 1（无叠钩，超集自证）");
        loadWorld3.invoke(mc, null, "", null);
        MCAHooks.out.flush();
        logged2 = swr1.toString();
        ok(logged2.contains("WORLD_LOADED null"), "a(null,...) 清场走 null 守卫");
        ok(MCAHooks.capturedWorld == world, "null 清场不清捕获（把手①保持）");
        Method runTick = mcC.getMethod("j");
        runTick.invoke(mc);
        runTick.invoke(mc);
        ok(MCAHooks.tickCount() == t0 + 2, "RUN_TICK j()V 回调计数 +2（本组 j 非 173 k）");

        // ---- 4. 织入 qv：HUD_RENDER EXIT；[§89] 拆列表腿=链解析+门关观测 ----
        byte[] rawQv = readTmp("a2out1401\\qv.class");
        byte[] wovenQv = new Transformers().transform(null, "qv", null, null, rawQv);
        ok(wovenQv != null, "qv transformed");
        ok(wovenQv.length > rawQv.length, "qv bytes grew");
        l.put("qv", wovenQv);
        Class<?> qvC = l.loadClass("qv");
        Object gui = qvC.getConstructor(mcC).newInstance(mc);
        Method hud = qvC.getMethod("a", float.class, boolean.class, int.class, int.class);
        hud.invoke(gui, Float.valueOf(0f), Boolean.FALSE, Integer.valueOf(0), Integer.valueOf(0));
        hud.invoke(gui, Float.valueOf(0f), Boolean.FALSE, Integer.valueOf(0), Integer.valueOf(0));
        MCAHooks.out.flush();
        String logged3 = swr1.toString();
        MCAHooks.out = null;
        ok(logged3.contains("HUD_RENDER #1") && logged3.contains("gate-closed")
                && !logged3.contains("HUD_PAINT") && !logged3.contains("HUD_HOOK_DISABLED"),
                "拆列表腿：链解析+门关观测（gate-closed），零绘制零降级，log=" + logged3.trim());
        ok(((Integer) qvC.getField("hud").get(gui)) == 2, "HUD 渲染本体两次跑过（hud=2）");

        System.out.println("InjectSmoke1401Test PASS (" + checks + " checks)");
    }
}
