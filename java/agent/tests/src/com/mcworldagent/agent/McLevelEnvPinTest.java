package com.mcworldagent.agent;

import java.io.FileInputStream;
import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.MessageDigest;

// [§139 Environment 边界批] 真 jar 字段字母对榫台架（15 件 Band 0 codec id 逐件跑）：
// registry envGroundF/envWaterF/envFluidF 钉值 → 本件 jar 的 World 类
// (net.minecraft.a.b.e) 反射核验=字段在位且=int 型；0104 代=ground/fluid 缺位负腿
// （registry null 槽）。金标准字母=逐件 javap 三证终审（generate(III[B)V 消费腿
// -1 比较链/Block.waterMoving 判等+istore 支、<init> defaultFluid=waterMoving.blockID、
// 0110 树 tiny 对照），转储=%TEMP%\mcaut\envfix\。戒律 2.2-5：逐件独立，禁借表。
// args: versionId jarPath。
public final class McLevelEnvPinTest {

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
        String ver = args[0];
        String jarPath = args[1];
        ok(VersionRegistry.activate(ver), ver + " activate");
        VersionTable T = VersionRegistry.current();
        ok(ver.equals(T.versionId), ver + " table bound");
        // 戒律 2.1-2：真 jar SHA1 对榫 registry 钉值
        ok(T.jarSha1 != null && T.jarSha1.equalsIgnoreCase(sha1File(jarPath)),
                ver + " jar SHA1 tie-out want=" + T.jarSha1);
        // codec 五槽门在=本件必属外挂 mclevel 激活集
        ok(McLevelCodec.active(), ver + " codec active");

        boolean band0104 = ver.startsWith("in-20100104");
        String[][] pinned = band0104
                ? new String[][] { { "envWaterF", "j" }, { "envSkyColorF", "k" },
                        { "envFogColorF", "l" }, { "envCloudColorF", "m" } }
                : new String[][] { { "envGroundF", "l" }, { "envWaterF", "k" },
                        { "envFluidF", "h" }, { "envCloudF", "m" },
                        // [§143] 颜色三键逐件直证（pins_color.jsonl 三腿：ctor ldc→sky、
                        // clouds.png 宿主读 sky+cloud、glFogf 宿主读 sky+fog）
                        { "envSkyColorF", "n" }, { "envFogColorF", "o" },
                        { "envCloudColorF", "p" } };
        URLClassLoader cl = new URLClassLoader(
                new URL[] { new File(jarPath).toURI().toURL() },
                McLevelEnvPinTest.class.getClassLoader());
        Class<?> wc = Class.forName("net.minecraft.a.b.e", false, cl);
        for (String[] p : pinned) {
            ok(p[1].equals(VersionTable.class.getField(p[0]).get(T)),
                    ver + " registry " + p[0] + "==" + p[1]);
            boolean found = false;
            for (Class<?> k = wc; k != null && k != Object.class; k = k.getSuperclass()) {
                try {
                    Field f = k.getDeclaredField(p[1]);
                    ok(f.getType() == int.class, ver + " " + p[0] + "=" + p[1] + " is int");
                    found = true;
                    break;
                } catch (NoSuchFieldException ignore) {
                }
            }
            ok(found, ver + " " + p[0] + " field " + p[1] + " present in jar World");
        }
        if (band0104) {
            // 0104 代断代负腿：ground/fluid 槽必 null（同代 World 无宿主字段，树+javap 双证）
            ok(T.envGroundF == null, ver + " envGroundF null (0104 缺位)");
            ok(T.envFluidF == null, ver + " envFluidF null (0104 缺位)");
            ok(T.envCloudF == null, ver + " envCloudF null (0104 缺位, §140)");
        }
        System.out.println("McLevelEnvPinTest(" + ver + ") checks=" + checks + " fails=" + fails);
        if (fails > 0) {
            System.exit(1);
        }
    }
}
