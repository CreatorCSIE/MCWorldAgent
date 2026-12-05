package com.mcworldagent.agent;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * [L-48c] 织入冒烟：GUI_SCREEN(ENTRY)+GUI_ACTION(REPLACE) 双钩对假 0313 屏类
 * c.e 实织——指纹五项全中、REPLACED 日志、类装载过 verifier、e_() 注入腿触达
 * GuiHijack.onScreenTick（GUI_FEED 证据）、a(r) 原方法体全弃（origAction 恒 -1）
 * 且 Cancel 分接生效。变换版 c.e 由子加载器 defineSelf（其余类委托父=同 Class
 * 对象无冲突，c.e 的祖先 c.i 字段面已含 b/c/d/e 四件）。
 */
public final class GuiHijackInjectTest {

    private static int checks;
    private static int fails;

    private static void ok(boolean cond, String name) {
        checks++;
        if (!cond) {
            fails++;
            System.out.println("FAIL " + name);
        }
    }

    public static void main(String[] args) throws Exception {
        ok(HookTargets.forClass("net/minecraft/a/a/f").length >= 0, "warm");
        HookTargets.Target[] g = new HookTargets.Target[] {
                new HookTargets.Target("net/minecraft/client/c/e", "e_", "()V",
                        0x0011, 1, HookTargets.ENTRY, HookTargets.GUI_SCREEN, "fake updateScreen"),
                new HookTargets.Target("net/minecraft/client/c/e", "a",
                        "(Lnet/minecraft/client/c/r;)V", 0x0014, 1, HookTargets.REPLACE,
                        HookTargets.GUI_ACTION, "fake actionPerformed"),
        };
        HookTargets.activateForTest(g);
        ok(HookTargets.forClass("net/minecraft/client/c/e").length == 2, "targets registered");
        byte[] orig = resource("net.minecraft.client.c.e");
        Transformers tf = new Transformers();
        StringWriter tlog = new StringWriter();
        Field tl = MCWorldAgent.class.getDeclaredField("transformLog");
        tl.setAccessible(true);
        Object prevT = tl.get(null);
        tl.set(null, new PrintWriter(tlog, true));
        byte[] out;
        try {
            out = tf.transform(null, "net/minecraft/client/c/e", null, null, orig);
        } finally {
            tl.set(null, prevT);
        }
        String t = tlog.toString();
        ok(out != null, "transform returned bytes");
        ok(t.contains("HOOKED fake updateScreen"), "GUI_SCREEN hooked");
        ok(t.contains("REPLACED fake actionPerformed"), "GUI_ACTION replaced");
        if (out == null) {
            System.out.println("---- transform log ----\n" + t + "\n-------------------------");
            finish();
            return;
        }

        ClassLoader app = GuiHijackInjectTest.class.getClassLoader();
        Class<?> eC = define(app, "net.minecraft.client.c.e", out);
        Class<?> iC = app.loadClass("net.minecraft.client.c.i");
        Class<?> rC = app.loadClass("net.minecraft.client.c.r");
        Class<?> dC = app.loadClass("net.minecraft.client.d");
        Class<?> aC = app.loadClass("net.minecraft.client.a");

        StringWriter sw = new StringWriter();
        PrintWriter prev = MCAHooks.out;
        MCAHooks.out = new PrintWriter(sw, true);
        try {
            GuiHijack.resetForTest();
            java.io.File tmp = java.nio.file.Files.createTempDirectory("mcagui-inj").toFile();
            Object mc = dC.getConstructor().newInstance();
            dC.getField("z").set(mc, tmp);
            dC.getField("p").set(mc, aC.getConstructor().newInstance());
            Object parent = iC.getConstructor().newInstance();

            Constructor<?> ctor = eC.getConstructor(iC);
            Object scr = ctor.newInstance(parent);
            iC.getField("b").set(scr, mc);
            iC.getField("c").set(scr, Integer.valueOf(854));
            iC.getField("d").set(scr, Integer.valueOf(480));
            iC.getField("e").set(scr, new ArrayList<Object>());
            eC.getMethod("initGuiFake").invoke(scr);

            // ENTRY 腿：e_() → onScreenTick → feed（saves 目录不存在=全空槽）
            eC.getMethod("e_").invoke(scr);
            ok(sw.toString().contains("GUI_FEED save=false slots=00000"),
                    "injected e_ reaches GuiHijack");
            ok(!sw.toString().contains("GUI_HIJACK_DISABLED"), "feed clean on injected shape");

            // REPLACE 腿：a(r) 原方法体已弃（origAction 恒 -1）；空槽点击静默
            @SuppressWarnings("unchecked")
            ArrayList<Object> btns = (ArrayList<Object>) iC.getField("e").get(scr);
            Method act = eC.getDeclaredMethod("a", rC);
            act.setAccessible(true);
            act.invoke(scr, btns.get(0));
            ok(Integer.valueOf(-1).equals(eC.getField("origAction").get(scr)),
                    "original actionPerformed body discarded");

            // Cancel 分接（id=6 → showScreen(parent)）
            act.invoke(scr, btns.get(6));
            ok(parent == dC.getField("shown").get(mc), "injected action dispatches cancel");
        } finally {
            MCAHooks.out = prev;
        }
        finish();
    }

    private static Class<?> define(ClassLoader app, String name, byte[] bytes) throws Exception {
        Method m = ClassLoader.class.getDeclaredMethod("defineClass", String.class,
                byte[].class, int.class, int.class);
        m.setAccessible(true);
        return (Class<?>) m.invoke(app, name, bytes, 0, bytes.length);
    }

    private static byte[] resource(String name) throws Exception {
        try (InputStream in = GuiHijackInjectTest.class.getClassLoader()
                .getResourceAsStream(name.replace('.', '/') + ".class")) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while (in != null && (n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
            }
            if (in == null) {
                throw new IllegalStateException("no resource " + name);
            }
            return bo.toByteArray();
        }
    }

    private static void finish() {
        System.out.println((fails == 0 ? "PASS" : "FAIL") + " GuiHijackInjectTest checks="
                + checks + " fails=" + fails);
        System.exit(fails == 0 ? 0 : 1);
    }
}
