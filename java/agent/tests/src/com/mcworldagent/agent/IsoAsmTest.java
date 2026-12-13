package com.mcworldagent.agent;

import com.mcworldagent.agent.modules.earlyindev.IsoAsm;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * [F7 DIFF 簇实造批（账本 §131）] IsoAsm 台架：真 jar 逐件形状对榫钉表
 * （tmp\f7survey\rulecheck.py 31 件镜像终审）+ 产出结构断言 + 双锚语义对榫
 * （0130/0223 补丁资源 forceUpdateAllRenderers 体逐指令归一全等）+ 负腿。
 * args: versionId jarPath。
 */
public final class IsoAsmTest {

    private static int checks;
    private static int fails;

    private static void ok(boolean cond, String name) {
        checks++;
        if (!cond) {
            fails++;
            System.out.println("FAIL " + name);
        }
    }

    /** 31 件钉表：ver, host(a.d/a.e 简写), R 字母, arr 字母, A/B, fb, fd, fe。 */
    private static final String[][] PIN = {
            {"in-20100125", "d", "h", "i", "A", null, null, null},
            {"in-20100128-2200", "d", "h", "i", "A", null, null, null},
            {"in-20100128-2304", "d", "h", "i", "A", null, null, null},
            {"in-20100129-1447", "d", "h", "i", "A", null, null, null},
            {"in-20100129-1452", "d", "h", "i", "A", null, null, null},
            {"in-20100131-2156", "d", "h", "i", "A", null, null, null},
            {"in-20100131-2229", "d", "h", "i", "A", null, null, null},
            {"in-20100131-2236", "d", "h", "i", "A", null, null, null},
            {"in-20100131-2241", "d", "h", "i", "A", null, null, null},
            {"in-20100131-2244", "d", "h", "i", "A", null, null, null},
            {"in-20100201-0025", "d", "h", "i", "A", null, null, null},
            {"in-20100201-2227", "d", "h", "i", "A", null, null, null},
            {"in-20100202", "d", "h", "h", "A", null, null, null},
            {"in-20100204-1541", "d", "h", "h", "A", null, null, null},
            {"in-20100204-2027", "d", "h", "h", "A", null, null, null},
            {"in-20100205-1558", "d", "g", "h", "A", null, null, null},
            {"in-20100205-2241", "d", "g", "h", "A", null, null, null},
            {"in-20100206-1437", "d", "g", "h", "A", null, null, null},
            {"in-20100206-2034", "d", "g", "h", "B", "b", "d", "e"},
            {"in-20100206-2103", "d", "g", "h", "B", "b", "d", "e"},
            {"in-20100207-1101", "d", "g", "h", "B", "b", "d", "e"},
            {"in-20100207-1647", "d", "g", "h", "B", "b", "d", "e"},
            {"in-20100207-1703", "d", "g", "h", "B", "b", "d", "e"},
            {"in-20100211-2327", "e", "h", "h", "B", "b", "d", "e"},
            {"in-20100212-1210", "e", "h", "h", "B", "b", "d", "e"},
            {"in-20100212-1622", "e", "h", "h", "B", "b", "d", "e"},
            {"in-20100213", "e", "h", "h", "B", "b", "d", "e"},
            {"in-20100214", "e", "h", "h", "B", "b", "d", "e"},
            {"in-20100218-0011", "e", "h", "h", "B", "b", "d", "e"},
            {"in-20100218-0016", "e", "h", "h", "B", "b", "d", "e"},
            {"in-20100219", "e", "h", "h", "B", "b", "d", "e"},
    };

    private static String sha1File(String path) throws Exception {
        java.io.FileInputStream fis = new java.io.FileInputStream(path);
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] buf = new byte[65536];
            int n;
            while ((n = fis.read(buf)) > 0) {
                md.update(buf, 0, n);
            }
            StringBuilder sb = new StringBuilder();
            for (byte x : md.digest()) {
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
        InputStream in = IsoAsmTest.class.getResourceAsStream(path);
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

    // ---------- 指令归一 ----------

    /** 跳转项（标签偏移读完后二次解析）。 */
    private static final class Jump {
        final String head;
        final Label label;

        Jump(String head, Label label) {
            this.head = head;
            this.label = label;
        }
    }

    /** 标签锚项（读完后二次解析）。 */
    private static final class LabelRef {
        final Label label;

        LabelRef(Label label) {
            this.label = label;
        }
    }

    /** 提取指定方法体的归一指令串清单（标签=首现序符号，跨实现鲁棒）。 */
    private static List<String> normBody(byte[] bytes, final String mName, final String mDesc) {
        final List<String> out = new ArrayList<String>();
        final java.util.IdentityHashMap<Label, String> ids =
                new java.util.IdentityHashMap<Label, String>();
        new ClassReader(bytes).accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc,
                                             String signature, String[] exceptions) {
                if (!name.equals(mName) || !desc.equals(mDesc)) {
                    return null;
                }
                return new MethodVisitor(Opcodes.ASM9) {
                    @Override
                    public void visitInsn(int op) {
                        out.add(insn(op));
                    }

                    @Override
                    public void visitIntInsn(int op, int arg) {
                        out.add(insn(op) + " " + arg);
                    }

                    @Override
                    public void visitVarInsn(int op, int var) {
                        out.add(insn(op) + " " + var);
                    }

                    @Override
                    public void visitTypeInsn(int op, String type) {
                        out.add(insn(op) + " " + type);
                    }

                    @Override
                    public void visitFieldInsn(int op, String owner, String name, String desc) {
                        out.add(insn(op) + " " + owner + "." + name + ":" + desc);
                    }

                    @Override
                    public void visitMethodInsn(int op, String owner, String name,
                                                String desc, boolean itf) {
                        out.add(insn(op) + " " + owner + "." + name + ":" + desc);
                    }

                    @Override
                    public void visitJumpInsn(int op, Label label) {
                        out.add(insn(op) + " ->" + id(ids, label));
                    }

                    @Override
                    public void visitLabel(Label label) {
                        out.add("L" + id(ids, label).substring(1));
                    }

                    @Override
                    public void visitLdcInsn(Object cst) {
                        out.add("LDC " + cst);
                    }

                    @Override
                    public void visitIincInsn(int var, int incr) {
                        out.add("IINC " + var + " " + incr);
                    }
                };
            }
        }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        return out;
    }

    private static String id(java.util.IdentityHashMap<Label, String> ids, Label l) {
        String s = ids.get(l);
        if (s == null) {
            s = "@" + ids.size();
            ids.put(l, s);
        }
        return s;
    }

    private static String insn(int op) {
        switch (op) {
            case Opcodes.NOP: return "NOP";
            case Opcodes.ACONST_NULL: return "ACONST_NULL";
            case Opcodes.ICONST_0: return "ICONST_0";
            case Opcodes.ICONST_1: return "ICONST_1";
            case Opcodes.ILOAD: return "ILOAD";
            case Opcodes.ALOAD: return "ALOAD";
            case Opcodes.AALOAD: return "AALOAD";
            case Opcodes.ARRAYLENGTH: return "ARRAYLENGTH";
            case Opcodes.ISTORE: return "ISTORE";
            case Opcodes.ASTORE: return "ASTORE";
            case Opcodes.POP: return "POP";
            case Opcodes.DUP: return "DUP";
            case Opcodes.IINC: return "IINC";
            case Opcodes.IFEQ: return "IFEQ";
            case Opcodes.IF_ICMPGE: return "IF_ICMPGE";
            case Opcodes.GOTO: return "GOTO";
            case Opcodes.RETURN: return "RETURN";
            case Opcodes.GETFIELD: return "GETFIELD";
            case Opcodes.PUTFIELD: return "PUTFIELD";
            case Opcodes.INVOKEVIRTUAL: return "INVOKEVIRTUAL";
            default: return "OP" + op;
        }
    }

    /** 期望新法体（钉表独立构造，符号标签序与 normBody 同规则）。 */
    private static List<String> expectedBody(String[] pin, String rgName) {
        String r = "net/minecraft/client/a/" + pin[2];
        String arr = pin[3];
        List<String> e = new ArrayList<String>();
        e.add("ICONST_0");
        e.add("ISTORE 1");
        e.add("L0");
        e.add("ILOAD 1");
        e.add("ALOAD 0");
        e.add("GETFIELD " + rgName + "." + arr + ":[L" + r + ";");
        e.add("ARRAYLENGTH");
        e.add("IF_ICMPGE ->@1");
        e.add("ALOAD 0");
        e.add("GETFIELD " + rgName + "." + arr + ":[L" + r + ";");
        e.add("ILOAD 1");
        e.add("AALOAD");
        e.add("ASTORE 2");
        e.add("ALOAD 2");
        e.add("GETFIELD " + r + ".c:Z");
        e.add("IFEQ ->@2");
        e.add("ALOAD 2");
        e.add("INVOKEVIRTUAL " + r + ".a:()V");
        e.add("ALOAD 2");
        e.add("ICONST_0");
        e.add("PUTFIELD " + r + ".c:Z");
        e.add("L2");
        if (pin[4].equals("B")) {
            e.add("ALOAD 2");
            e.add("ICONST_1");
            e.add("PUTFIELD " + r + "." + pin[5] + ":Z");
            e.add("ALOAD 2");
            e.add("ICONST_1");
            e.add("PUTFIELD " + r + "." + pin[6] + ":Z");
            e.add("ALOAD 2");
            e.add("ICONST_0");
            e.add("PUTFIELD " + r + "." + pin[7] + ":Z");
        }
        e.add("IINC 1 1");
        e.add("GOTO ->@0");
        e.add("L1");
        e.add("RETURN");
        return e;
    }

    // ---------- 宿主产出结构核对 ----------

    private static int u2(byte[] b, int p) {
        return (b[p] & 0xFF) << 8 | b[p + 1] & 0xFF;
    }

    private static boolean eqRange(byte[] a, int a0, int a1, byte[] b, int b0, int b1) {
        if (a1 - a0 != b1 - b0) {
            return false;
        }
        for (int i = 0; i < a1 - a0; i++) {
            if (a[a0 + i] != b[b0 + i]) {
                return false;
            }
        }
        return true;
    }

    /** 解析 cp 尾部追加后的产出：核对区域补丁 + 新 methodref 指向 + 其余字节等。 */
    private static void checkHostOut(String ver, byte[] orig, byte[] out,
                                     IsoAsm.HostShape h) throws Exception {
        ok(out != null && out.length > orig.length, ver + " host out grows (cp append)");
        if (out == null) {
            return;
        }
        int extra = out.length - orig.length;
        ok(eqRange(out, 0, 8, orig, 0, 8), ver + " host header equal");
        int oldCp = u2(orig, 8);
        int newCp = u2(out, 8);
        ok(newCp > oldCp && newCp - oldCp <= 4, ver + " host cp_count +" + (newCp - oldCp));
        int cpLen = h.cpEnd - 10;
        boolean cpEq = eqRange(out, 10, 10 + cpLen, orig, 10, 10 + cpLen);
        if (!cpEq) {
            for (int i = 0; i < cpLen; i++) {
                if (out[10 + i] != orig[10 + i]) {
                    System.out.println("DBG cp diff at +" + i + " out=" + out[10 + i]
                            + " orig=" + orig[10 + i] + " cpEnd=" + h.cpEnd);
                    break;
                }
            }
        }
        ok(cpEq, ver + " host cp body equal");
        // 区域前段
        int preLen = h.regionStart - h.cpEnd;
        ok(eqRange(out, h.cpEnd + extra, h.cpEnd + extra + preLen,
                orig, h.cpEnd, h.regionStart), ver + " host bytes before region equal");
        // 区域
        int rs = h.regionStart + extra;
        ok(out[rs] == (byte) 0xB6, ver + " host region starts INVOKEVIRTUAL");
        int mref = u2(out, rs + 1);
        ok(out[rs + 3] == 0 && out[rs + 4] == 0, ver + " host region NOP pad");
        // 原区域必须是 ALOAD+INVOKEVIRTUAL
        ok(orig[h.regionStart] == (byte) 0x19 && orig[h.regionStart + 2] == (byte) 0xB6,
                ver + " host orig region was ALOAD+INVOKEVIRTUAL");
        // 尾段
        ok(eqRange(out, rs + 5, out.length, orig, h.regionStart + 5, orig.length),
                ver + " host bytes after region equal");
        // 新 methodref 解析：owner=rgClass name=forceUpdateAllRenderers desc=()V
        String[] mr = resolveMref(out, mref);
        ok(mr != null && IsoAsm.RG_CLASS.equals(mr[0]) && mr[0].equals(h.rgClass)
                && IsoAsm.NEW_METHOD.equals(mr[1]) && "()V".equals(mr[2]),
                ver + " host new methodref resolves " + Arrays.toString(mr));
        // 新法在 rgRewrite 产出中在位（跨类一致性由活窗兜底，此处仅 rg 腿自洽）
        // 结构可解析性
        try {
            new ClassReader(out);
            ok(true, ver + " host out parseable");
        } catch (IllegalArgumentException bad) {
            ok(false, ver + " host out parseable: " + bad);
        }
    }

    /** 最小 cp 解析：methodref → [class, name, desc]。 */
    private static String[] resolveMref(byte[] b, int idx) {
        int cpCount = u2(b, 8);
        if (idx <= 0 || idx >= cpCount) {
            return null;
        }
        int[] tag = new int[cpCount];
        int[] e1 = new int[cpCount];
        int[] e2 = new int[cpCount];
        int[] uOff = new int[cpCount];
        int[] uLen = new int[cpCount];
        int p = 10;
        for (int i = 1; i < cpCount; i++) {
            int t = b[p] & 0xFF;
            tag[i] = t;
            p++;
            switch (t) {
                case 1: {
                    int len = u2(b, p);
                    uOff[i] = p + 2;
                    uLen[i] = len;
                    p += 2 + len;
                    break;
                }
                case 7: case 8: case 16:
                    e1[i] = u2(b, p);
                    p += 2;
                    break;
                case 3: case 4:
                    p += 4;
                    break;
                case 5: case 6:
                    p += 8;
                    i++;
                    break;
                case 9: case 10: case 11: case 12: case 17: case 18:
                    e1[i] = u2(b, p);
                    e2[i] = u2(b, p + 2);
                    p += 4;
                    break;
                case 15:
                    p += 3;
                    break;
                default:
                    return null;
            }
        }
        if (tag[idx] != 10 || tag[e2[idx]] != 12) {
            return null;
        }
        return new String[]{utf(b, uOff, uLen, e1[e1[idx]]),
                utf(b, uOff, uLen, e1[e2[idx]]), utf(b, uOff, uLen, e2[e2[idx]])};
    }

    private static String utf(byte[] b, int[] uOff, int[] uLen, int i) {
        return i <= 0 || i >= uOff.length || uLen[i] == 0 ? ""
                : new String(b, uOff[i], uLen[i], java.nio.charset.StandardCharsets.UTF_8);
    }

    // ---------- 主流程 ----------

    public static void main(String[] args) throws Exception {
        String ver = args[0];
        String jarPath = args[1];
        String[] pin = null;
        for (String[] row : PIN) {
            if (row[0].equals(ver)) {
                pin = row;
            }
        }
        ok(pin != null, ver + " in pin table");
        if (pin == null) {
            System.exit(1);
        }
        ok(VersionRegistry.activate(ver), ver + " activate");
        HookTargets.activate(ver);
        VersionTable t = VersionRegistry.current();
        ok(t.jarSha1 != null && t.jarSha1.equalsIgnoreCase(sha1File(jarPath)),
                ver + " jar SHA1 tie-out want=" + t.jarSha1);

        ZipFile zf = new ZipFile(jarPath);
        byte[] rgOrig = readEntry(zf, IsoAsm.RG_CLASS + ".class");
        String hostCls = "net/minecraft/client/a/" + pin[1];
        byte[] hostOrig = readEntry(zf, hostCls + ".class");
        ok(rgOrig != null, ver + " RG entry");
        ok(hostOrig != null, ver + " host entry");

        // --- RG 形状对榫钉表 ---
        IsoAsm.RgShape s = IsoAsm.rgShape(rgOrig);
        ok(s != null, ver + " rgShape found");
        if (s != null) {
            ok(("net/minecraft/client/a/" + pin[2]).equals(s.renderer),
                    ver + " renderer=" + s.renderer);
            ok(pin[3].equals(s.arrayField), ver + " arrayField=" + s.arrayField);
            ok("a".equals(s.rebuild) && "c".equals(s.dirty),
                    ver + " rebuild/dirty=" + s.rebuild + "/" + s.dirty);
            ok(("B".equals(pin[4])) == s.typeB, ver + " typeB=" + s.typeB);
            if ("B".equals(pin[4])) {
                ok(pin[5].equals(s.fb) && pin[6].equals(s.fd) && pin[7].equals(s.fe),
                        ver + " flags=" + s.fb + "/" + s.fd + "/" + s.fe);
            }
            // --- RG 改写产出 ---
            byte[] rgOut = IsoAsm.rgRewrite(rgOrig, s);
            List<String> body = normBody(rgOut, IsoAsm.NEW_METHOD, "()V");
            List<String> exp = expectedBody(pin, s.rgName);
            ok(body.equals(exp), ver + " RG body equals expected"
                    + (body.equals(exp) ? "" : "\n  got=" + body + "\n  exp=" + exp));
            // passthrough 完整性：方法数 +1、原方法全在
            Set<String> before = methodKeys(rgOrig);
            Set<String> after = methodKeys(rgOut);
            ok(after.size() == before.size() + 1 && after.containsAll(before),
                    ver + " RG passthrough methods +1");
            ok(after.contains("public " + IsoAsm.NEW_METHOD + "()V")
                    || after.contains(IsoAsm.NEW_METHOD + "()V"), ver + " RG new method present");
            // major≥50 帧数
            if (s.major >= 50) {
                int fc = frameCount(rgOut);
                ok(fc >= 3, ver + " RG major52 frames=" + fc);
            }
            // Transformers 链腿日志
            StringWriter log = new StringWriter();
            PrintWriter saved = MCWorldAgent.transformLog;
            MCWorldAgent.transformLog = new PrintWriter(log);
            try {
                byte[] out = new Transformers().transform(null, IsoAsm.RG_CLASS, null, null, rgOrig);
                ok(out != null, ver + " Transformers ISOFIX-ASM-RG applied");
                ok(log.toString().contains("ISOFIX-ASM-RG " + IsoAsm.RG_CLASS),
                        ver + " Transformers RG log");
            } finally {
                MCWorldAgent.transformLog = saved;
            }
        }

        // --- 宿主形状 + 改写 ---
        IsoAsm.HostShape h = IsoAsm.hostShape(hostOrig);
        ok(h != null, ver + " hostShape found");
        if (h != null) {
            ok(IsoAsm.RG_CLASS.equals(h.rgClass), ver + " host rgClass=" + h.rgClass);
            ok("a".equals(h.updName), ver + " host updName=" + h.updName);
            ok("b".equals(h.grabName) && "()V".equals(h.grabDesc),
                    ver + " host grab=" + h.grabName + h.grabDesc);
            ok("net/minecraft/client/d".equals(h.mcFieldType),
                    ver + " host mcFieldType=" + h.mcFieldType);
            byte[] hostOut = IsoAsm.hostRewrite(hostOrig, h);
            checkHostOut(ver, hostOrig, hostOut, h);
            StringWriter log2 = new StringWriter();
            PrintWriter saved2 = MCWorldAgent.transformLog;
            MCWorldAgent.transformLog = new PrintWriter(log2);
            try {
                byte[] out2 = new Transformers().transform(null, hostCls, null, null, hostOrig);
                ok(out2 != null, ver + " Transformers ISOFIX-ASM-HOST applied");
                ok(log2.toString().contains("ISOFIX-ASM-HOST " + hostCls), ver + " Transformers host log");
            } finally {
                MCWorldAgent.transformLog = saved2;
            }
        }

        // --- 负腿 ---
        ok(IsoAsm.transform("net/minecraft/client/a/x", rgOrig) == null,
                ver + " non-target class untouched");
        // disable=ISOFIX 回退
        Set<String> savedDisabled = MCWorldAgent.disabled;
        MCWorldAgent.disabled = new HashSet<String>(Arrays.asList("ISOFIX"));
        try {
            ok(new Transformers().transform(null, IsoAsm.RG_CLASS, null, null, rgOrig) == null,
                    ver + " disable=ISOFIX RG passthrough");
            ok(new Transformers().transform(null, hostCls, null, null, hostOrig) == null,
                    ver + " disable=ISOFIX host passthrough");
        } finally {
            MCWorldAgent.disabled = savedDisabled;
        }
        // 异版不串染：激活非白名单版（0223=替换腿件）喂 RG 字节
        ok(VersionRegistry.activate("in-20100223"), "in-20100223 activate (gate leg)");
        HookTargets.activate("in-20100223");
        ok(IsoAsm.transform(IsoAsm.RG_CLASS, rgOrig) == null, ver + " non-whitelist version gate");
        ok(VersionRegistry.activate(ver), ver + " reactivate");
        HookTargets.activate(ver);

        // --- 双锚语义对榫（0130=A 型 / 0223=B 型，补丁资源 vs 本模块产出） ---
        anchorLeg(zf, jarPath, "in-20100130", "/isofix/in-20100130/net/minecraft/client/a/b.class");
        anchorLeg(zf, jarPath, "in-20100223", "/isofix/in-20100223/net/minecraft/client/a/b.class");

        zf.close();
        System.out.println("IsoAsmTest " + ver + ": checks=" + checks + " fails=" + fails);
        System.exit(fails == 0 ? 0 : 1);
    }

    private static void anchorLeg(ZipFile cur, String jarPath, String anchorVer, String resPath) {
        try {
            String dir = new java.io.File(jarPath).getParent();
            ZipFile azf = new ZipFile(new java.io.File(dir, anchorVer + ".jar"));
            byte[] origRg = readEntry(azf, IsoAsm.RG_CLASS + ".class");
            byte[] patch = readResource(resPath);
            azf.close();
            if (origRg == null || patch == null) {
                ok(false, "anchor " + anchorVer + " inputs present");
                return;
            }
            IsoAsm.RgShape s = IsoAsm.rgShape(origRg);
            ok(s != null, "anchor " + anchorVer + " rgShape");
            if (s == null) {
                return;
            }
            byte[] out = IsoAsm.rgRewrite(origRg, s);
            List<String> mine = normBody(out, IsoAsm.NEW_METHOD, "()V");
            List<String> theirs = normBody(patch, IsoAsm.NEW_METHOD, "()V");
            ok(!theirs.isEmpty() && mine.equals(theirs),
                    "anchor " + anchorVer + " body tie-out"
                            + (mine.equals(theirs) ? "" : "\n  mine=" + mine + "\n  patch=" + theirs));
        } catch (Exception e) {
            ok(false, "anchor " + anchorVer + " leg error " + e);
        }
    }

    private static Set<String> methodKeys(byte[] bytes) {
        final Set<String> out = new HashSet<String>();
        new ClassReader(bytes).accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc,
                                             String signature, String[] exceptions) {
                out.add(name + desc);
                return null;
            }
        }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        return out;
    }

    private static int frameCount(byte[] bytes) {
        final int[] n = new int[1];
        new ClassReader(bytes).accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc,
                                             String signature, String[] exceptions) {
                if (!IsoAsm.NEW_METHOD.equals(name) || !"()V".equals(desc)) {
                    return null;
                }
                return new MethodVisitor(Opcodes.ASM9) {
                    @Override
                    public void visitFrame(int type, int nl, Object[] l, int ns, Object[] st) {
                        n[0]++;
                    }
                };
            }
        }, 0);
        return n[0];
    }
}
