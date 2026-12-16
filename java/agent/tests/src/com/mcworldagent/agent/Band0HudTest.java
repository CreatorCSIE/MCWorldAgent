package com.mcworldagent.agent;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * [§147 Band 0 HUD 补钉批] 台架：in-20100114 假件（rootb0 b.k/b.i/o 三扩）驱动
 * MCAHooks.onHud 全链（ctor 三参放宽腿+门关观测+player-null 静默+门开实画 y0=22 排版）
 * + 表侧五槽/钩六元组对榫 + 0104 gate=b 断代腿 + 真 0110 件 b.k 织入冒烟
 * （INVOKESTATIC onHud 入 a()V+public final 不变+parent-last 链接过）。
 * args: versionId(0110 织入件) jarPath。
 */
public final class Band0HudTest {

    private static int checks;
    private static int fails;

    private static void ok(boolean cond, String name) {
        checks++;
        if (!cond) {
            fails++;
            System.out.println("FAIL " + name);
        }
    }

    static final class HudSniff extends ClassVisitor {
        final List<String> hits = new ArrayList<String>();
        int aAccess = -1;

        HudSniff() {
            super(Opcodes.ASM9);
        }

        @Override
        public MethodVisitor visitMethod(int access, String name, String desc,
                                         String sig, String[] ex) {
            if (!"a".equals(name) || !"()V".equals(desc)) {
                return null;
            }
            aAccess = access;
            return new MethodVisitor(Opcodes.ASM9) {
                @Override
                public void visitMethodInsn(int op, String owner, String n,
                                            String d, boolean itf) {
                    if (op == Opcodes.INVOKESTATIC && "com/mcworldagent/agent/MCAHooks"
                            .equals(owner) && "onHud".equals(n)) {
                        hits.add("onHud");
                    }
                }
            };
        }
    }

    public static void main(String[] args) throws Exception {
        // ---- 表侧对榫 ----
        ok(VersionRegistry.activate("in-20100114"), "activate 0114");
        VersionTable T = VersionRegistry.current();
        String hr = T.hookSpecs.get("HUD_RENDER");
        ok("net/minecraft/client/b/k|a|()V|17|1|EXIT".equals(hr), "HUD_RENDER spec: " + hr);
        ok("f".equals(T.hudPlayerF) && "m".equals(T.hudFontF) && "v".equals(T.hudSettingsF)
                && "d".equals(T.hudDebugGateF), "hud slots f/m/v/d");
        ok(T.hudPaintY0 != null && T.hudPaintY0.intValue() == 32, "hudPaintY0=32 (§147b)");
        ok(VersionRegistry.activate("in-20100104-2154"), "activate 0104-2154");
        VersionTable T4 = VersionRegistry.current();
        ok("b".equals(T4.hudDebugGateF), "0104 gate=b");
        ok("net/minecraft/client/b/k|a|()V|17|1|EXIT".equals(T4.hookSpecs.get("HUD_RENDER")),
                "0104 HUD_RENDER same shape");

        // ---- 假件驱动 onHud 全链（0114 表） ----
        ok(VersionRegistry.activate("in-20100114"), "reactivate 0114");
        net.minecraft.client.d mc = new net.minecraft.client.d();
        net.minecraft.client.b.k gui = new net.minecraft.client.b.k(mc, 320, 240);
        StringWriter sw = new StringWriter();
        PrintWriter prev = MCAHooks.out;
        MCAHooks.out = new PrintWriter(sw, true);
        try {
            // 门关：仅渲染循环存活观测，零绘制
            MCAHooks.onHud(gui);
            String log = sw.toString();
            ok(log.contains("HUD_RENDER #1 (gate-closed)"), "gate-closed obs: " + log);
            ok(!log.contains("HUD_HOOK_DISABLED"), "no DISABLED (gate-closed)");
            ok(net.minecraft.client.b.i.draws.isEmpty(), "no draws (gate-closed)");
            // 门开+player 未就位（加载窗）：静默无画无崩
            mc.v.d = true;
            MCAHooks.onHud(gui);
            ok(net.minecraft.client.b.i.draws.isEmpty(), "no draws (player null)");
            ok(!sw.toString().contains("HUD_HOOK_DISABLED"), "no DISABLED (player null)");
            // 门开+player 就位：实画 y0=32 起（§147b 纠案=列底 y12 留一空行，
            // §125④ 底=12 带统一口径；XYZ/seed/javaagents 行距 10）
            net.minecraft.a.b.e w = new net.minecraft.a.b.e();
            net.minecraft.a.a.d p = new net.minecraft.a.a.d(w);
            p.f = 1.5f;
            p.g = 64f;
            p.h = 2.5f;
            mc.f = p;
            MCAHooks.onHud(gui);
            List<String> draws = net.minecraft.client.b.i.draws;
            ok(draws.size() >= 3, "draws>=3: " + draws);
            ok(draws.contains("XYZ 1.50 / 64.00 / 2.50@2,32"), "XYZ@2,32: " + draws);
            ok(draws.contains("seed Fetching...@2,42"), "seed@2,42");
            ok(draws.contains("javaagents:@2,52"), "agents@2,52");
            ok(sw.toString().contains("HUD_PAINT #1"), "HUD_PAINT #1 log");
            ok(!sw.toString().contains("HUD_HOOK_DISABLED"), "no DISABLED across legs: "
                    + (sw.toString().contains("HUD_HOOK_DISABLED") ? sw : ""));
        } finally {
            MCAHooks.out = prev;
        }

        // ---- 真件 b.k 织入冒烟（args=vid jar ×N，覆盖 0104 gate=b 断代件） ----
        for (int ai = 0; ai + 1 < args.length; ai += 2) {
            String vid = args[ai];
            ok(VersionRegistry.activate(vid), "activate " + vid);
            HookTargets.activate(vid); // 钩组索引重建（InjectGateTest 同序）
            ok(HookTargets.forClass("net/minecraft/client/b/k").length == 1,
                    vid + " b.k target in group");
            byte[] raw;
            try (JarFile jf = new JarFile(args[ai + 1])) {
                java.util.zip.ZipEntry e = jf.getEntry("net/minecraft/client/b/k.class");
                ok(e != null, vid + " b.k entry in real jar");
                java.io.InputStream in = jf.getInputStream(e);
                java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) {
                    bo.write(buf, 0, n);
                }
                raw = bo.toByteArray();
            }
            byte[] out = new Transformers().transform(null, "net/minecraft/client/b/k",
                    null, null, raw);
            ok(out != null && out != raw, vid + " b.k woven");
            HudSniff sn = new HudSniff();
            new ClassReader(out).accept(sn, 0);
            ok(sn.hits.size() == 1, vid + " onHud x1 (single RETURN): " + sn.hits.size());
            ok(sn.aAccess == 17, vid + " a()V access kept 17: " + sn.aAccess);
            ClassLoader jl = new java.net.URLClassLoader(
                    new java.net.URL[]{new java.io.File(args[ai + 1]).toURI().toURL()},
                    Band0HudTest.class.getClassLoader());
            Class<?> c = new InjectGateTest.Loader(jl, "net.minecraft.client.b.k", out)
                    .loadClass("net.minecraft.client.b.k");
            ok(c.getDeclaredMethods().length > 0, vid + " woven b.k links (HotSpot verify)");
            ok(c.getMethod("a").getParameterTypes().length == 0, vid + " a()V survives");
        }

        System.out.println("Band0HudTest checks=" + checks + " fails=" + fails);
        if (fails > 0) {
            System.exit(1);
        }
    }
}
