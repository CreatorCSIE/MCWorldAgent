package com.mcworldagent.agent;

import com.mcworldagent.agent.modules.earlyinfdev.ReimplContainers;
import com.mcworldagent.agent.modules.earlyinfdev.ReimplCore;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * [E1] era REPLACE 织入冒烟（账本 §52）：0227/0313 真实 jar 的
 * BlockChest/BlockFurnace.blockActivated(World,III,EntityPlayer)Z 经泛化
 * ReplaceMV 注入后——①指纹五项全中→REPLACED 日志；②产出字节非 null；
 * ③ASM 直读产出体：入口即 ALOAD0/1 ILOAD2/3/4 ALOAD5 → INVOKESTATIC
 * ReimplContainers.on{Chest,Furnace}Activate(Object,Object,III,Object)Z → IRETURN，
 * 且原体指令全弃（无原 super/return 链）。不跑游戏循环（活体腿另窗）。
 */
public final class EraInjectTest {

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
        String jarPath = args[0];
        boolean is227 = jarPath.contains("20100227");
        String ver = is227 ? "inf-20100227" : "inf-20100313";
        VersionRegistry.activate(ver);
        HookTargets.activate(ver);
        URLClassLoader cl = new URLClassLoader(
                new URL[]{new java.io.File(jarPath).toURI().toURL()},
                EraInjectTest.class.getClassLoader());
        String[][] faces = {
                {"net/minecraft/a/a/b/a", "chest-activate", "onChestActivate"},
                {"net/minecraft/a/a/b/s", "furnace-activate", "onFurnaceActivate"},
        };
        for (String[] face : faces) {
            byte[] orig = read(cl, face[0].replace('/', '.'));
            ok(orig != null, face[2] + " orig bytes present");
            Transformers tf = new Transformers();
            StringWriter tlog = new StringWriter();
            Field tl = MCWorldAgent.class.getDeclaredField("transformLog");
            tl.setAccessible(true);
            Object prevT = tl.get(null);
            tl.set(null, new PrintWriter(tlog, true));
            byte[] out;
            try {
                out = tf.transform(cl, face[0], null, null, orig);
            } finally {
                tl.set(null, prevT);
            }
            String t = tlog.toString();
            ok(out != null, face[2] + " transform returned bytes");
            ok(t.contains("REPLACED"), face[2] + " REPLACED logged: " + firstLine(t));
            if (out == null) {
                continue;
            }
            boolean[] seen = new boolean[3]; // 0=invokestatic 1=ireturn 2=原体全弃(无其它 invoke)
            seen[2] = true;
            new ClassReader(out).accept(new ClassVisitor(Opcodes.ASM9) {
                @Override
                public MethodVisitor visitMethod(int access, final String name, String desc,
                                                 String sig, String[] ex) {
                    if (!"a".equals(name) || !desc.endsWith("IIILnet/minecraft/a/c/e/a;)Z")) {
                        return null;
                    }
                    return new MethodVisitor(Opcodes.ASM9) {
                        @Override
                        public void visitMethodInsn(int op, String owner, String m,
                                                    String d, boolean itf) {
                            if (op == Opcodes.INVOKESTATIC
                                    && "com/mcworldagent/agent/modules/earlyinfdev/ReimplContainers".equals(owner)
                                    && face[2].equals(m)
                                    && "(Ljava/lang/Object;Ljava/lang/Object;IIILjava/lang/Object;)Z".equals(d)) {
                                seen[0] = true;
                            } else {
                                seen[2] = false; // 有其它实调用=原体未全弃
                            }
                        }

                        @Override
                        public void visitInsn(int op) {
                            if (op == Opcodes.IRETURN) {
                                seen[1] = true;
                            }
                        }
                    };
                }
            }, 0);
            ok(seen[0], face[2] + " body INVOKESTATIC ReimplContainers." + face[2]);
            ok(seen[1], face[2] + " body IRETURN present");
            ok(seen[2], face[2] + " 原体全弃（无其它 invoke）");
        }
        // [§52 修复批三腿] renderEntities 死桩 REPLACE：client/a/b 的
        // a(La/d/a;Lclient/a/b/c;F)V 体=ALOAD0 ALOAD1 ALOAD2 FLOAD3
        // INVOKESTATIC ReimplCore.renderEra(Object,Object,Object,F)V RETURN。
        {
            byte[] orig = read(cl, "net.minecraft.client.a.b");
            ok(orig != null, "renderGlobal bytes present");
            Transformers tf = new Transformers();
            StringWriter tlog = new StringWriter();
            Field tl = MCWorldAgent.class.getDeclaredField("transformLog");
            tl.setAccessible(true);
            Object prevT = tl.get(null);
            tl.set(null, new PrintWriter(tlog, true));
            byte[] out;
            try {
                out = tf.transform(cl, "net/minecraft/client/a/b", null, null, orig);
            } finally {
                tl.set(null, prevT);
            }
            ok(out != null, "render-entities transform returned bytes");
            ok(tlog.toString().contains("REPLACED"),
                    "render-entities REPLACED logged: " + firstLine(tlog.toString()));
            if (out != null) {
                final boolean[] seen = {false, false, true}; // invokestatic/return/原体全弃
                new ClassReader(out).accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override
                    public MethodVisitor visitMethod(int access, String name, String desc,
                                                     String sig, String[] ex) {
                        if (!"a".equals(name)
                                || !"(Lnet/minecraft/a/d/a;Lnet/minecraft/client/a/b/c;F)V".equals(desc)) {
                            return null;
                        }
                        return new MethodVisitor(Opcodes.ASM9) {
                            @Override
                            public void visitMethodInsn(int op, String owner, String m,
                                                        String d, boolean itf) {
                                if (op == Opcodes.INVOKESTATIC
                                        && "com/mcworldagent/agent/modules/earlyinfdev/ReimplCore".equals(owner)
                                        && "renderEra".equals(m)
                                        && ("(Ljava/lang/Object;Ljava/lang/Object;"
                                        + "Ljava/lang/Object;F)V").equals(d)) {
                                    seen[0] = true;
                                } else {
                                    seen[2] = false;
                                }
                            }

                            @Override
                            public void visitInsn(int op) {
                                if (op == Opcodes.RETURN) {
                                    seen[1] = true;
                                }
                            }
                        };
                    }
                }, 0);
                ok(seen[0], "renderEra INVOKESTATIC present");
                ok(seen[1], "renderEra RETURN present");
                ok(seen[2], "renderEra 原体全弃（死桩指令不落）");
            }
        }
        cl.close();
        System.out.println((fails == 0 ? "PASS" : "FAIL") + " EraInjectTest(" + ver
                + ") checks=" + checks + " fails=" + fails);
        System.exit(fails == 0 ? 0 : 1);
    }

    private static String firstLine(String s) {
        int nl = s.indexOf('\n');
        return (nl < 0 ? s : s.substring(0, nl)).trim();
    }

    private static byte[] read(ClassLoader cl, String name) throws Exception {
        try (InputStream in = cl.getResourceAsStream(name.replace('.', '/') + ".class")) {
            if (in == null) {
                return null;
            }
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
            }
            return bo.toByteArray();
        }
    }
}
