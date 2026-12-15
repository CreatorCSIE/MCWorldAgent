package com.mcworldagent.agent;

import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.MessageDigest;

// [§141/gap318] Indev spawn AI 挂接面真 jar 对榫台架（20 件=18 件+0204×2 勘误批）：registry setAIM/
// aiLivingClassG 钉值 → 本件 jar 反射核验三证：①EL(net.minecraft.a.b.d) 持
// public final void <setAIM>(net.minecraft.a.b.a) 单参法；②AILiving=net.minecraft.a.b.b
// 为 public 类、extends a.b.a、无参 public 构造器（原版 MobSpawner 配方 new AILiving()
// 实证）；③mob 白名单 mob=a.b.d+spawnEntityM 在位（挂接腿可达性门）。
// 负腿件（无 jar 需求）：0205×2/0213/0223+pre-0122/Band A 共 24 件双槽必 null
// （0204×2=§141 勘误批转正腿，形制与 18 件带同构受损）。
// 落名别名先例：jar 按 SHA1 扫描对榫（戒律 2.1-2），不信文件名。
public final class AiPinTest {

    private static int checks;
    private static int fails;

    private static void ok(boolean cond, String name) {
        checks++;
        if (!cond) {
            fails++;
            System.out.println("FAIL " + name);
        }
    }

    private static String sha1File(String path) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        FileInputStream fis = new FileInputStream(path);
        try {
            byte[] buf = new byte[1 << 16];
            int n;
            while ((n = fis.read(buf)) > 0) {
                md.update(buf, 0, n);
            }
        } finally {
            fis.close();
        }
        StringBuilder sb = new StringBuilder();
        for (byte b : md.digest()) {
            sb.append(String.format("%02x", Byte.valueOf(b)));
        }
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        if ("neg".equals(args[0])) {
            // 负腿批：args[1..]=vid，双槽必 null
            for (int i = 1; i < args.length; i++) {
                VersionTable t = VersionRegistry.byVersionId(args[i]);
                ok(t != null, args[i] + " table present");
                ok(t == null || (t.setAIM == null && t.aiLivingClassG == null),
                        args[i] + " AI slots null (免修/挂账负腿)");
            }
            System.out.println("AiPinTest(neg) checks=" + checks + " fails=" + fails);
            if (fails > 0) {
                System.exit(1);
            }
            return;
        }
        String ver = args[0];
        File dir = new File(args[1]);
        // [§142] 字母组参数化：args[2..4]=EL/AIL/AIB（默认 Band C a.b.*；Band 0 传 a.a.*）
        String EL = args.length > 2 ? args[2] : "net.minecraft.a.b.d";
        String AIL = args.length > 3 ? args[3] : "net.minecraft.a.b.b";
        String AIB = args.length > 4 ? args[4] : "net.minecraft.a.b.a";
        ok(VersionRegistry.activate(ver), ver + " activate");
        VersionTable T = VersionRegistry.current();
        ok("a".equals(T.setAIM), ver + " registry setAIM==a");
        ok(AIL.equals(T.aiLivingClassG), ver + " registry aiLivingClassG==" + AIL);
        ok(EL.equals(T.mobClasses.get("mob")), ver + " mob==" + EL);
        ok(T.spawnEntityM != null, ver + " spawnEntityM pinned");
        // SHA1 扫描对榫（落名≠索引名先例）
        File jar = null;
        File[] fs = dir.listFiles();
        if (fs != null) {
            for (int i = 0; i < fs.length && jar == null; i++) {
                if (!fs[i].getName().endsWith(".jar")) {
                    continue;
                }
                if (T.jarSha1.equalsIgnoreCase(sha1File(fs[i].getPath()))) {
                    jar = fs[i];
                }
            }
        }
        if (jar == null) {
            System.out.println("SKIP " + ver + " jar absent (SHA1 无对榫件)");
            System.out.println("AiPinTest(" + ver + ") checks=" + checks + " fails=" + fails);
            if (fails > 0) {
                System.exit(1);
            }
            return;
        }
        URLClassLoader cl = new URLClassLoader(
                new URL[] { jar.toURI().toURL() },
                AiPinTest.class.getClassLoader());
        Class<?> el = Class.forName(EL, false, cl);
        Class<?> ail = Class.forName(AIL, false, cl);
        Class<?> aib = Class.forName(AIB, false, cl);
        ok(el.getSuperclass() != null && T.entityClassG.equals(
                el.getSuperclass().getName()), ver + " EL extends Entity");
        ok(Modifier.isAbstract(aib.getModifiers()), ver + " AI base abstract");
        ok(AIB.equals(ail.getSuperclass().getName()), ver + " AILiving extends AI");
        Constructor<?> ctor = ail.getConstructor();
        ok(ctor != null, ver + " AILiving public no-arg ctor");
        Method m = null;
        try {
            m = el.getMethod(T.setAIM, aib);
        } catch (NoSuchMethodException ignore) {
        }
        ok(m != null && m.getReturnType() == void.class
                && Modifier.isFinal(m.getModifiers()) && Modifier.isPublic(m.getModifiers()),
                ver + " EL." + T.setAIM + "(AI) public final void present");
        System.out.println("AiPinTest(" + ver + ") checks=" + checks + " fails=" + fails);
        if (fails > 0) {
            System.exit(1);
        }
    }
}
