package com.mcworldagent.agent;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * [L-66 实现批，账本 §92] 0413/0414 六叶+Giant NEW_CTOR 配方实 jar 台架：
 * 真 jar 叶字节（<init>(World) 被 NMS 剥=复缺前提实锤）→ Transformers 织入
 * （7+4k 常量段发射）→ parent-last define → 与游戏自然生成腿同形反射
 * getConstructor(World.class).newInstance(world)（bench 传 null=super 链
 * 零 world 解引用，javap 链体实锤）→ putfield 值逐字段对榫 0415 原生体。
 * 判据=CTOR-INJECTED 日志+实例化成功+字段值全中（texture 非 null=渲染腿立）。
 */
public final class InjectCtor0413Test {

    private static int checks;
    private static int fails;

    private static void ok(boolean cond, String name) {
        checks++;
        if (!cond) {
            fails++;
            System.out.println("FAIL " + name);
        }
    }

    /** parent-last：目标类用织入字节定义，其余委托 jar loader（父链解析）。 */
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

    /** 沿类层级找首个声明字段（=JVM 字段解析序，同名多义面与字节码一致）。 */
    private static Object field(Object inst, String name) throws Exception {
        for (Class<?> c = inst.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(inst);
            } catch (NoSuchFieldException nf) {
                // 继续向上
            }
        }
        throw new NoSuchFieldException(name + " @ " + inst.getClass());
    }

    public static void main(String[] args) throws Exception {
        String jarPath = args[0];
        boolean is13 = jarPath.contains("20100413");
        String ver = is13 ? "inf-20100413" : "inf-20100414";
        VersionRegistry.activate(ver);
        HookTargets.activate(ver);
        URLClassLoader cl = new URLClassLoader(
                new URL[]{new java.io.File(jarPath).toURI().toURL()},
                InjectCtor0413Test.class.getClassLoader());
        Class<?> worldCls = cl.loadClass("net.minecraft.a.a.g");
        String ctorDesc = "(Lnet/minecraft/a/a/g;)V";

        // {internalName, key, 配方段数, 期望字段名=值（String 原样；Float/Integer/Boolean 装箱比较；
        //  含 super 链默认值腿：zombie X=20=Monster 链、skeleton an=0.7=EntityLiving 链）}
        Object[][] faces = {
            {"net/minecraft/a/c/a/f", "ZOMBIE_CTOR", Integer.valueOf(3), new Object[]{"W", "/mob/zombie.png",
                    "an", Float.valueOf(0.5f), "a", Integer.valueOf(5),
                    "X", Integer.valueOf(20)}},
            {"net/minecraft/a/c/a/c", "SKELETON_CTOR", Integer.valueOf(1), new Object[]{"W", "/mob/skeleton.png",
                    "an", Float.valueOf(0.7f)}},
            {"net/minecraft/a/c/a/d", "CREEPER_CTOR", Integer.valueOf(3), new Object[]{"R", Integer.valueOf(30),
                    "S", Integer.valueOf(-1), "W", "/mob/creeper.png"}},
            {"net/minecraft/a/c/a/b", "SPIDER_CTOR", Integer.valueOf(4), new Object[]{"W", "/mob/spider.png",
                    "w", Float.valueOf(1.4f), "x", Float.valueOf(0.9f),
                    "an", Float.valueOf(0.8f)}},
            {"net/minecraft/a/c/b/b", "SHEEP_CTOR", Integer.valueOf(4), new Object[]{"a", Boolean.FALSE,
                    "W", "/mob/sheep.png", "w", Float.valueOf(0.9f),
                    "x", Float.valueOf(1.3f)}},
            {"net/minecraft/a/c/b/c", "PIG_CTOR", Integer.valueOf(3), new Object[]{"W", "/mob/pig.png",
                    "w", Float.valueOf(0.9f), "x", Float.valueOf(0.9f)}},
            {"net/minecraft/a/c/a/a", "GIANT_CTOR", Integer.valueOf(6), new Object[]{"W", "/mob/zombie.png",
                    "an", Float.valueOf(0.5f), "a", Integer.valueOf(50),
                    "X", Integer.valueOf(200), "w", Float.valueOf(3.6f),
                    "x", Float.valueOf(10.8f)}},
        };

        for (int i = 0; i < faces.length; i++) {
            final String internal = (String) faces[i][0];
            String key = (String) faces[i][1];
            int recipeN = ((Integer) faces[i][2]).intValue();
            Object[] want = (Object[]) faces[i][3];
            String dotted = internal.replace('/', '.');

            byte[] orig = read(cl, dotted);
            ok(orig != null, key + " orig bytes present");
            if (orig == null) {
                continue;
            }
            // 前提实锤：原体无 <init>(World)（复缺窗口，expectedHits=0 依据）
            final boolean[] hadCtor = {false};
            new ClassReader(orig).accept(new ClassVisitor(Opcodes.ASM9) {
                @Override
                public MethodVisitor visitMethod(int access, String name, String desc,
                                                 String sig, String[] ex) {
                    if ("<init>".equals(name) && ctorDesc.equals(desc)) {
                        hadCtor[0] = true;
                    }
                    return null;
                }
            }, ClassReader.SKIP_CODE);
            ok(!hadCtor[0], key + " 原体确无 (World) 构造器");

            HookTargets.Target[] ts = HookTargets.forClass(internal);
            ok(ts.length == 1 && HookTargets.NEW_CTOR == ts[0].injectMode
                    && key.toLowerCase().replace('_', '-').equals(ts[0].hookId)
                    && ts[0].ctorFields != null && ts[0].ctorFields.length == recipeN,
                    key + " 1 NEW_CTOR target with " + recipeN + " fields");

            Transformers tf = new Transformers();
            StringWriter tlog = new StringWriter();
            Field tl = MCWorldAgent.class.getDeclaredField("transformLog");
            tl.setAccessible(true);
            Object prevT = tl.get(null);
            tl.set(null, new PrintWriter(tlog, true));
            byte[] out;
            try {
                out = tf.transform(cl, internal, null, null, orig);
            } finally {
                tl.set(null, prevT);
            }
            ok(out != null, key + " transform returned bytes");
            String log = tlog.toString();
            ok(log.contains("CTOR-INJECTED json:" + ver + ":" + key)
                    && log.contains("fields=" + recipeN),
                    key + " CTOR-INJECTED logged: " + log.trim());
            if (out == null) {
                continue;
            }

            Loader l = new Loader(cl, dotted, out);
            Class<?> c = l.loadClass(dotted);
            Constructor<?> ctor;
            try {
                ctor = c.getConstructor(worldCls); // 自然生成腿同形反射
                checks++;
            } catch (NoSuchMethodException nf) {
                fails++;
                System.out.println("FAIL " + key + " getConstructor(World) missing");
                continue;
            }
            Object inst = ctor.newInstance((Object) null);
            checks++;
            for (int j = 0; j < want.length; j += 2) {
                Object got = field(inst, (String) want[j]);
                ok(want[j + 1].equals(got), key + " ." + want[j] + "=" + want[j + 1]
                        + " got=" + got);
            }
        }
        cl.close();
        System.out.println((fails == 0 ? "PASS" : "FAIL") + " InjectCtor0413Test(" + ver
                + ") checks=" + checks + " fails=" + fails);
        System.exit(fails == 0 ? 0 : 1);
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
