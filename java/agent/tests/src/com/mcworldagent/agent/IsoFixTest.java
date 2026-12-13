package com.mcworldagent.agent;

import com.mcworldagent.agent.modules.earlyindev.IsoFix;

import org.objectweb.asm.ClassReader;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.security.MessageDigest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * [IsoFix 批（账本 §126）] 等轴截图补丁整类替换台架：
 * 真 jar SHA1 对榫 → 补丁资源在位+SHA1 钉档等值 → this_class 对榫 →
 * Transformers 替换腿产出=补丁字节逐等+ISOFIX-REPLACED 日志 →
 * 白名单外类名不受染 → 异版不串染 → disable=ISOFIX 回退纯原字节。
 * args: versionId jarPath（跑在 $jar 件上=同时验 jar 资源腿）。
 */
public final class IsoFixTest {

    private static int checks;
    private static int fails;

    private static void ok(boolean cond, String name) {
        checks++;
        if (!cond) {
            fails++;
            System.out.println("FAIL " + name);
        }
    }

    private static String sha1(byte[] b) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] h = md.digest(b);
        StringBuilder sb = new StringBuilder();
        for (byte x : h) {
            sb.append(String.format("%02x", x));
        }
        return sb.toString();
    }

    private static String sha1File(String path) throws Exception {
        java.io.FileInputStream fis = new java.io.FileInputStream(path);
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] buf = new byte[65536];
            int n;
            while ((n = fis.read(buf)) > 0) {
                md.update(buf, 0, n);
            }
            byte[] h = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte x : h) {
                sb.append(String.format("%02x", x));
            }
            return sb.toString();
        } finally {
            fis.close();
        }
    }

    private static byte[] readEntry(ZipFile zf, String name) throws Exception {
        ZipEntry e = zf.getEntry(name);
        if (e == null) {
            return null;
        }
        InputStream in = zf.getInputStream(e);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } finally {
            in.close();
        }
    }

    private static byte[] readResource(String path) throws Exception {
        InputStream in = IsoFixTest.class.getResourceAsStream(path);
        if (in == null) {
            return null;
        }
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } finally {
            in.close();
        }
    }

    private static boolean eq(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != b.length) {
            return false;
        }
        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) {
                return false;
            }
        }
        return true;
    }

    /** 白名单清单（与 IsoFix 表同源断言：件×类二维全枚举）。 */
    private static String[] classesOf(String ver) {
        if ("in-20100130".equals(ver) || "in-20100129-2332".equals(ver)) {
            return new String[]{"net/minecraft/client/a/b", "net/minecraft/client/a/d"};
        }
        if ("in-20100223".equals(ver)) {
            return new String[]{"net/minecraft/client/a/b", "net/minecraft/client/a/e"};
        }
        return new String[0];
    }

    /** [F7 普查批] 补丁别名（与 IsoFix.PATCH_ALIAS 同源）：0129-2332→0130 资源面。 */
    private static String anchorOf(String ver) {
        return "in-20100129-2332".equals(ver) ? "in-20100130" : ver;
    }

    public static void main(String[] args) throws Exception {
        String ver = args[0];
        String jarPath = args[1];
        ok(VersionRegistry.activate(ver), ver + " activate");
        HookTargets.activate(ver);
        VersionTable t = VersionRegistry.current();
        // 戒律 2.1-2：真 jar SHA1 对榫 registry 钉值
        ok(t.jarSha1 != null && t.jarSha1.equalsIgnoreCase(sha1File(jarPath)),
                ver + " jar SHA1 tie-out want=" + t.jarSha1);
        String[] classes = classesOf(ver);
        ok(classes.length == 2, ver + " whitelist shape");

        // 全 4 件补丁资源在位 + SHA1 钉档等值（跑在 agent jar 上=jar 资源腿实证）
        for (String pv : new String[]{"in-20100130", "in-20100223"}) {
            for (String pc : classesOf(pv)) {
                byte[] res = readResource("/isofix/" + pv + "/" + pc + ".class");
                ok(res != null, "resource present " + pv + "/" + pc);
                if (res == null) {
                    continue;
                }
                ok(IsoFix.PATCH_SHA1.get(pv + "|" + pc).equals(sha1(res)),
                        "resource SHA1 pin " + pv + "/" + pc);
                // this_class 对榫（替换字节声明名=条目路径名，防错放件）
                String thisName = new ClassReader(res).getClassName();
                ok(pc.equals(thisName), "this_class tie-out " + pv + "/" + pc
                        + " got=" + thisName);
            }
        }

        ZipFile zf = new ZipFile(jarPath);
        StringWriter log = new StringWriter();
        PrintWriter pw = new PrintWriter(log);
        java.io.PrintWriter saved = MCWorldAgent.transformLog;
        MCWorldAgent.transformLog = pw;
        try {
            for (String cls : classes) {
                byte[] orig = readEntry(zf, cls + ".class");
                ok(orig != null, ver + " jar entry " + cls);
                if (orig == null) {
                    continue;
                }
                byte[] res = readResource("/isofix/" + anchorOf(ver) + "/" + cls + ".class");
                // 替换腿产出=补丁字节逐等
                byte[] out = new Transformers().transform(null, cls, null, null, orig);
                ok(eq(out, res), ver + " ISOFIX replace equals patch " + cls);
                ok(log.toString().contains("ISOFIX-REPLACED " + cls),
                        ver + " ISOFIX log " + cls);
                // 补丁≠原件（真替换发生，非透传假绿）
                ok(!eq(res, orig), ver + " patch differs from original " + cls);
            }
            // 白名单外类名不受染（同包第三类，无钩组=恒 null）
            byte[] probe = readEntry(zf, classes[0] + ".class");
            ok(new Transformers().transform(null, "net/minecraft/client/a/c",
                    null, null, probe) == null, ver + " non-whitelist untouched");
            // disable=ISOFIX 回退纯原字节
            java.util.Set<String> savedDisabled = MCWorldAgent.disabled;
            MCWorldAgent.disabled = new java.util.HashSet<String>(
                    java.util.Arrays.asList("ISOFIX"));
            try {
                ok(new Transformers().transform(null, classes[0], null, null, probe) == null,
                        ver + " disable=ISOFIX passthrough");
            } finally {
                MCWorldAgent.disabled = savedDisabled;
            }
        } finally {
            MCWorldAgent.transformLog = saved;
            pw.close();
            zf.close();
        }

        // 异版不串染：激活带内非白名单版，喂本补丁目标类名 → 产出不得等补丁字节
        for (String other : new String[]{"in-20100202", "in-20100213"}) {
            if (!VersionRegistry.activate(other)) {
                ok(false, other + " activate (contamination leg)");
                continue;
            }
            HookTargets.activate(other);
            byte[] patch = readResource("/isofix/" + anchorOf(ver) + "/net/minecraft/client/a/b.class");
            StringWriter l2 = new StringWriter();
            MCWorldAgent.transformLog = new PrintWriter(l2);
            try {
                byte[] out = new Transformers().transform(null,
                        "net/minecraft/client/a/b", null, null, patch);
                ok(!eq(out, patch), other + " no cross-version contamination");
                // [§131] 0202/0213 后=ISOFIX-ASM 白名单版，ISOFIX-ASM-* 日志属预期；
                // 串染判据收紧=不得走替换腿（ISOFIX-REPLACED）
                ok(!l2.toString().contains("ISOFIX-REPLACED"), other + " no ISOFIX replace log");
            } finally {
                MCWorldAgent.transformLog = saved;
            }
        }

        System.out.println("IsoFixTest " + ver + ": checks=" + checks + " fails=" + fails);
        System.exit(fails == 0 ? 0 : 1);
    }
}
