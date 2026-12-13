package com.mcworldagent.agent.modules.earlyindev;

import com.mcworldagent.agent.MCAHooks;
import com.mcworldagent.agent.VersionRegistry;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * [F7 DIFF 簇补丁实造批（账本 §131）] Indev 31 件 F7 等轴截图缺陷的 ASM 外科手术
 * 改写模块——§126 替换腿（0130/0223/0129-2332）之外，一套代码盖 31 件 DIFF 版本。
 * 用户判决路线=原位改写禁整类替换重编；禁改 jar 纪律不变（transform 期内存改写）。
 *
 * 两腿（字母全部运行时形状发现，戒律 2.2-5；tmp\f7survey\rulecheck.py 31 件镜像
 * 终审全 OK 后钉形制）：
 * - RG 腿（net/minecraft/client/a/b，36 件普查类名稳定）：ClassReader→
 *   ClassWriter(COMPUTE_MAXS) 原方法全 passthrough + 新法 forceUpdateAllRenderers()V，
 *   体逐指令镜像 §126 补丁件（双锚 0130=A 型 / 0223=B 型归一对账）。形制发现链：
 *   gate 法=单引用参 void 法含 float 2500.0f（唯一）→ renderer=gate 法 checkcast
 *   目标（唯一）→ 脏形制=gate 法相邻四指令 INVOKEVIRTUAL R.rebuild()V / ALOAD /
 *   ICONST_0 / PUTFIELD R.dirty Z（唯一）→ 池数组=frustum 法（单引用参且参类 ∈
 *   net/minecraft/client/a/ + arraylength+aaload + getfield [LR;；唯一法唯一字段，
 *   排 RG 恒有两个 [LR; 数组之歧）→ B 型=含 glBeginQueryARB+glEndQueryARB 法；
 *   Fe=glEnd 后 ≤8 真指令内 ICONST_1;PUTFIELD R.f Z 唯一；Fb/Fd=GETFIELD R.x Z
 *   紧跟 IFNE L 且 [i+2,L) 段含 ICONST_1;PUTFIELD R.y Z，三元互异过滤后唯一。
 *   major≥50 新法显式 F_FULL 帧（回边处局部 2 死=合法 javac 形制）。
 * - 宿主腿（白名单逐版钉 a.d/a.e）：grab 法=码内边界处 ldc "mc_map_" 法（唯一）；
 *   链=[ALOAD, GETFIELD this.mcField→T, GETFIELD T.rgField→X, ALOAD, INVOKEVIRTUAL
 *   X.upd(Lp;)V] 且 p ∈ net/minecraft/ ∉ net/minecraft/client/（排 (Lk;)V 相机链；
 *   正常渲染法 a/e(float) 的同名调用点不在 grab 法内不触），grab 法内唯一。
 *   原位等长改写=原始节字节手术：cp 尾追加 Utf8×≤2+Methodref，区域
 *   [ALOAD arg(2B), INVOKEVIRTUAL(3B)] → INVOKEVIRTUAL forceUpdate(3B)+NOP×2，
 *   其余字节逐位不动=偏移全不动，major 50+ StackMapTable 天然有效；
 *   分支目标/异常表边界落开区间 (argOff, invOff+3)=响亮放弃。
 *
 * 发现失败=ISOFIX-ASM-NO-SHAPE 响亮日志回退原字节（宁缺勿错染）。
 * disable=ISOFIX 整面关闭由 Transformers 调用点判（与替换腿同门）。
 */
public final class IsoAsm {

    private IsoAsm() {
    }

    /** RG 类内部名（36 件普查稳定）。 */
    public static final String RG_CLASS = "net/minecraft/client/a/b";
    /** 新法名（与 §126 补丁件一致）。 */
    public static final String NEW_METHOD = "forceUpdateAllRenderers";

    /** LABEL 伪指令 op 码（相邻/窗口按真指令计，标签仅定段界）。 */
    private static final int LABEL_MARK = -1;

    /** 31 件白名单：versionId → 宿主类内部名（VERDICT-f7 普查逐版钉表；
     *  0122-2251/0124×2=NO-GATE 免补丁，0130/0129-2332/0223=替换腿已盖不入表）。 */
    public static final Map<String, String> WHITELIST = new LinkedHashMap<String, String>();
    static {
        String[] hostD = {
                "in-20100125", "in-20100128-2200", "in-20100128-2304",
                "in-20100129-1447", "in-20100129-1452", "in-20100131-2156",
                "in-20100131-2229", "in-20100131-2236", "in-20100131-2241",
                "in-20100131-2244", "in-20100201-0025", "in-20100201-2227",
                "in-20100202", "in-20100204-1541", "in-20100204-2027",
                "in-20100205-1558", "in-20100205-2241", "in-20100206-1437",
                "in-20100206-2034", "in-20100206-2103", "in-20100207-1101",
                "in-20100207-1647", "in-20100207-1703"};
        String[] hostE = {
                "in-20100211-2327", "in-20100212-1210", "in-20100212-1622",
                "in-20100213", "in-20100214", "in-20100218-0011",
                "in-20100218-0016", "in-20100219"};
        for (String v : hostD) {
            WHITELIST.put(v, "net/minecraft/client/a/d");
        }
        for (String v : hostE) {
            WHITELIST.put(v, "net/minecraft/client/a/e");
        }
    }

    /** 运行时入口（版本门+白名单门+类名门；形状失败=null 原字节）。 */
    public static byte[] transform(String className, byte[] bytes) {
        String ver = VersionRegistry.currentVersionId();
        String host = ver == null ? null : WHITELIST.get(ver);
        if (host == null) {
            return null;
        }
        try {
            if (RG_CLASS.equals(className)) {
                RgShape s = rgShape(bytes);
                if (s == null) {
                    MCAHooks.log("ISOFIX-ASM-NO-SHAPE " + ver + " RG " + className);
                    return null;
                }
                return rgRewrite(bytes, s);
            }
            if (host.equals(className)) {
                HostShape h = hostShape(bytes);
                if (h == null) {
                    MCAHooks.log("ISOFIX-ASM-NO-SHAPE " + ver + " HOST " + className);
                    return null;
                }
                return hostRewrite(bytes, h);
            }
        } catch (Throwable t) {
            MCAHooks.log("ISOFIX-ASM-SKIP " + ver + " " + className + ": " + t);
        }
        return null;
    }

    // ============================ RG 腿 ============================

    /** RG 形状发现结果（字母全运行时发现）。 */
    public static final class RgShape {
        public String rgName;
        public String renderer;
        public String arrayField;
        public String rebuild;
        public String dirty;
        public boolean typeB;
        public String fb, fd, fe;
        public int major;
    }

    /** 单指令记录。 */
    private static final class Ins {
        final int op;
        final String owner, name, desc;
        final Label label;
        final Object cst;

        Ins(int op) {
            this(op, null, null, null, null, null);
        }

        Ins(int op, String owner, String name, String desc, Label label, Object cst) {
            this.op = op;
            this.owner = owner;
            this.name = name;
            this.desc = desc;
            this.label = label;
            this.cst = cst;
        }
    }

    private static final class MRec {
        final String name, desc;
        final List<Ins> raw = new ArrayList<Ins>();
        List<Ins> ri;              // 真指令表
        Map<Label, Integer> lpos;  // 标签→真指令位置

        MRec(String name, String desc) {
            this.name = name;
            this.desc = desc;
        }

        void finalizeList() {
            ri = new ArrayList<Ins>(raw.size());
            lpos = new HashMap<Label, Integer>();
            for (Ins x : raw) {
                if (x.op == LABEL_MARK) {
                    if (!lpos.containsKey(x.label)) {
                        lpos.put(x.label, ri.size());
                    }
                } else {
                    ri.add(x);
                }
            }
        }
    }

    /** RG 形状发现（一次 accept 全量记录后规则判定；失败=null）。 */
    public static RgShape rgShape(byte[] bytes) {
        if (bytes == null || bytes.length < 10) {
            return null;
        }
        final List<MRec> ms = new ArrayList<MRec>();
        final String[] thisName = new String[1];
        try {
            new ClassReader(bytes).accept(new ClassVisitor(Opcodes.ASM9) {
                @Override
                public void visit(int version, int access, String name, String signature,
                                  String superName, String[] interfaces) {
                    thisName[0] = name;
                }

                @Override
                public MethodVisitor visitMethod(int access, String name, String desc,
                                                 String signature, String[] exceptions) {
                    final MRec m = new MRec(name, desc);
                    ms.add(m);
                    return new MethodVisitor(Opcodes.ASM9) {
                        @Override
                        public void visitInsn(int op) {
                            m.raw.add(new Ins(op));
                        }

                        @Override
                        public void visitIntInsn(int op, int arg) {
                            m.raw.add(new Ins(op));
                        }

                        @Override
                        public void visitVarInsn(int op, int var) {
                            m.raw.add(new Ins(op));
                        }

                        @Override
                        public void visitTypeInsn(int op, String type) {
                            m.raw.add(new Ins(op, null, null, type, null, null));
                        }

                        @Override
                        public void visitFieldInsn(int op, String owner, String fname, String fdesc) {
                            m.raw.add(new Ins(op, owner, fname, fdesc, null, null));
                        }

                        @Override
                        public void visitMethodInsn(int op, String owner, String mname,
                                                    String mdesc, boolean itf) {
                            m.raw.add(new Ins(op, owner, mname, mdesc, null, null));
                        }

                        @Override
                        public void visitJumpInsn(int op, Label label) {
                            m.raw.add(new Ins(op, null, null, null, label, null));
                        }

                        @Override
                        public void visitLabel(Label label) {
                            m.raw.add(new Ins(LABEL_MARK, null, null, null, label, null));
                        }

                        @Override
                        public void visitLdcInsn(Object cst) {
                            m.raw.add(new Ins(Opcodes.LDC, null, null, null, null, cst));
                        }

                        @Override
                        public void visitIincInsn(int var, int incr) {
                            m.raw.add(new Ins(Opcodes.IINC));
                        }

                        @Override
                        public void visitMultiANewArrayInsn(String d, int dims) {
                            m.raw.add(new Ins(Opcodes.MULTIANEWARRAY));
                        }

                        @Override
                        public void visitInvokeDynamicInsn(String n, String d,
                                                           org.objectweb.asm.Handle b, Object... a) {
                            m.raw.add(new Ins(Opcodes.INVOKEDYNAMIC));
                        }

                        @Override
                        public void visitTableSwitchInsn(int min, int max, Label d, Label... o) {
                            m.raw.add(new Ins(Opcodes.TABLESWITCH));
                        }

                        @Override
                        public void visitLookupSwitchInsn(Label dflt, int[] keys, Label[] labels) {
                            m.raw.add(new Ins(Opcodes.LOOKUPSWITCH));
                        }
                    };
                }
            }, 0);
        } catch (IllegalArgumentException e) {
            return null; // 坏字节=不碰
        }
        for (MRec m : ms) {
            m.finalizeList();
        }
        // 1. gate 法：(Lref;)V + float 2500.0f，唯一
        List<MRec> gates = new ArrayList<MRec>();
        for (MRec m : ms) {
            if (!isSingleRefVoid(m.desc)) {
                continue;
            }
            for (Ins x : m.ri) {
                if (x.op == Opcodes.LDC && x.cst instanceof Float
                        && ((Float) x.cst).floatValue() == 2500.0f) {
                    gates.add(m);
                    break;
                }
            }
        }
        if (gates.size() != 1) {
            return null;
        }
        MRec gate = gates.get(0);
        // 2. renderer = gate 法 checkcast 目标，唯一
        Set<String> cc = new HashSet<String>();
        for (Ins x : gate.ri) {
            if (x.op == Opcodes.CHECKCAST) {
                cc.add(x.desc);
            }
        }
        if (cc.size() != 1) {
            return null;
        }
        final String r = cc.iterator().next();
        final String arrDesc = "[L" + r + ";";
        // 3. 脏形制（gate 法相邻四真指令），唯一
        Set<String> dirty = new HashSet<String>();
        List<Ins> gi = gate.ri;
        for (int i = 0; i + 3 < gi.size(); i++) {
            Ins a = gi.get(i), b = gi.get(i + 1), c = gi.get(i + 2), d = gi.get(i + 3);
            if (a.op == Opcodes.INVOKEVIRTUAL && r.equals(a.owner) && "()V".equals(a.desc)
                    && b.op == Opcodes.ALOAD && c.op == Opcodes.ICONST_0
                    && d.op == Opcodes.PUTFIELD && r.equals(d.owner) && "Z".equals(d.desc)) {
                dirty.add(a.name + "|" + d.name);
            }
        }
        if (dirty.size() != 1) {
            return null;
        }
        String[] xf = dirty.iterator().next().split("\\|");
        // 4. 池数组：frustum 法唯一 + 字段唯一
        Set<String> arrFields = new HashSet<String>();
        int frustumN = 0;
        for (MRec m : ms) {
            String p = singleRefParam(m.desc);
            if (p == null || !p.startsWith("net/minecraft/client/a/")) {
                continue;
            }
            boolean al = false, aa = false;
            Set<String> fs = new HashSet<String>();
            for (Ins x : m.ri) {
                if (x.op == Opcodes.ARRAYLENGTH) {
                    al = true;
                } else if (x.op == Opcodes.AALOAD) {
                    aa = true;
                } else if (x.op == Opcodes.GETFIELD && thisName[0].equals(x.owner)
                        && arrDesc.equals(x.desc)) {
                    fs.add(x.name);
                }
            }
            if (al && aa && !fs.isEmpty()) {
                frustumN++;
                arrFields.addAll(fs);
            }
        }
        if (frustumN != 1 || arrFields.size() != 1) {
            return null;
        }
        RgShape s = new RgShape();
        s.rgName = thisName[0];
        s.renderer = r;
        s.arrayField = arrFields.iterator().next();
        s.rebuild = xf[0];
        s.dirty = xf[1];
        // 5. B 型判定 + 三标志
        boolean hasQ = false;
        for (MRec m : ms) {
            boolean bg = false, en = false;
            for (Ins x : m.ri) {
                if (x.op == Opcodes.INVOKESTATIC
                        && "org/lwjgl/opengl/ARBOcclusionQuery".equals(x.owner)) {
                    if ("glBeginQueryARB".equals(x.name)) {
                        bg = true;
                    } else if ("glEndQueryARB".equals(x.name)) {
                        en = true;
                    }
                }
            }
            if (bg && en) {
                hasQ = true;
            }
        }
        s.typeB = hasQ;
        if (hasQ) {
            Set<String> feSet = new HashSet<String>();
            for (MRec m : ms) {
                List<Ins> ri = m.ri;
                for (int i = 1; i < ri.size(); i++) {
                    Ins p = ri.get(i - 1), q = ri.get(i);
                    if (q.op == Opcodes.PUTFIELD && r.equals(q.owner) && "Z".equals(q.desc)
                            && p.op == Opcodes.ICONST_1) {
                        for (int j = Math.max(0, i - 9); j < i; j++) {
                            Ins z = ri.get(j);
                            if (z.op == Opcodes.INVOKESTATIC
                                    && "org/lwjgl/opengl/ARBOcclusionQuery".equals(z.owner)
                                    && "glEndQueryARB".equals(z.name)) {
                                feSet.add(q.name);
                                break;
                            }
                        }
                    }
                }
            }
            if (feSet.size() != 1) {
                return null;
            }
            s.fe = feSet.iterator().next();
            Set<String> cands = new HashSet<String>();
            for (MRec m : ms) {
                List<Ins> ri = m.ri;
                for (int i = 0; i + 1 < ri.size(); i++) {
                    Ins g = ri.get(i), n = ri.get(i + 1);
                    if (!(g.op == Opcodes.GETFIELD && r.equals(g.owner) && "Z".equals(g.desc)
                            && n.op == Opcodes.IFNE)) {
                        continue;
                    }
                    Integer endObj = m.lpos.get(n.label);
                    if (endObj == null) {
                        continue;
                    }
                    for (int k = i + 2; k < endObj; k++) {
                        if (ri.get(k).op == Opcodes.PUTFIELD && r.equals(ri.get(k).owner)
                                && "Z".equals(ri.get(k).desc) && ri.get(k - 1).op == Opcodes.ICONST_1) {
                            cands.add(g.name + "|" + ri.get(k).name);
                        }
                    }
                }
            }
            Set<String> good = new HashSet<String>();
            for (String c : cands) {
                String[] xy = c.split("\\|");
                if (!xy[0].equals(xy[1]) && !xy[0].equals(s.fe) && !xy[1].equals(s.fe)) {
                    good.add(c);
                }
            }
            if (good.size() != 1) {
                return null;
            }
            String[] xy = good.iterator().next().split("\\|");
            s.fb = xy[0];
            s.fd = xy[1];
        }
        s.major = (bytes[6] & 0xFF) << 8 | (bytes[7] & 0xFF);
        return s;
    }

    private static boolean isSingleRefVoid(String desc) {
        return desc != null && desc.startsWith("(L") && desc.endsWith(";)V")
                && desc.indexOf(';') == desc.length() - 3;
    }

    /** (Lp;)V → p；否则 null。 */
    private static String singleRefParam(String desc) {
        return isSingleRefVoid(desc) ? desc.substring(2, desc.length() - 3) : null;
    }

    /** RG 改写：passthrough 全类 + 新法（体逐指令镜像补丁）。 */
    public static byte[] rgRewrite(byte[] bytes, RgShape s) {
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        new ClassReader(bytes).accept(new ClassVisitor(Opcodes.ASM9, cw) {
        }, 0);
        boolean frames = s.major >= 50;
        MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, NEW_METHOD, "()V", null, null);
        mv.visitCode();
        Label head = new Label();
        Label skip = new Label();
        Label end = new Label();
        mv.visitInsn(Opcodes.ICONST_0);
        mv.visitVarInsn(Opcodes.ISTORE, 1);
        mv.visitLabel(head);
        if (frames) {
            mv.visitFrame(Opcodes.F_FULL, 2, new Object[]{s.rgName, "I"}, 0, null);
        }
        mv.visitVarInsn(Opcodes.ILOAD, 1);
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitFieldInsn(Opcodes.GETFIELD, s.rgName, s.arrayField, "[L" + s.renderer + ";");
        mv.visitInsn(Opcodes.ARRAYLENGTH);
        mv.visitJumpInsn(Opcodes.IF_ICMPGE, end);
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitFieldInsn(Opcodes.GETFIELD, s.rgName, s.arrayField, "[L" + s.renderer + ";");
        mv.visitVarInsn(Opcodes.ILOAD, 1);
        mv.visitInsn(Opcodes.AALOAD);
        mv.visitVarInsn(Opcodes.ASTORE, 2);
        mv.visitVarInsn(Opcodes.ALOAD, 2);
        mv.visitFieldInsn(Opcodes.GETFIELD, s.renderer, s.dirty, "Z");
        mv.visitJumpInsn(Opcodes.IFEQ, skip);
        mv.visitVarInsn(Opcodes.ALOAD, 2);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, s.renderer, s.rebuild, "()V", false);
        mv.visitVarInsn(Opcodes.ALOAD, 2);
        mv.visitInsn(Opcodes.ICONST_0);
        mv.visitFieldInsn(Opcodes.PUTFIELD, s.renderer, s.dirty, "Z");
        mv.visitLabel(skip);
        if (frames) {
            mv.visitFrame(Opcodes.F_FULL, 3, new Object[]{s.rgName, "I", s.renderer}, 0, null);
        }
        if (s.typeB) {
            mv.visitVarInsn(Opcodes.ALOAD, 2);
            mv.visitInsn(Opcodes.ICONST_1);
            mv.visitFieldInsn(Opcodes.PUTFIELD, s.renderer, s.fb, "Z");
            mv.visitVarInsn(Opcodes.ALOAD, 2);
            mv.visitInsn(Opcodes.ICONST_1);
            mv.visitFieldInsn(Opcodes.PUTFIELD, s.renderer, s.fd, "Z");
            mv.visitVarInsn(Opcodes.ALOAD, 2);
            mv.visitInsn(Opcodes.ICONST_0);
            mv.visitFieldInsn(Opcodes.PUTFIELD, s.renderer, s.fe, "Z");
        }
        mv.visitIincInsn(1, 1);
        mv.visitJumpInsn(Opcodes.GOTO, head);
        mv.visitLabel(end);
        if (frames) {
            mv.visitFrame(Opcodes.F_FULL, 2, new Object[]{s.rgName, "I"}, 0, null);
        }
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(0, 0); // COMPUTE_MAXS 重算，占位合法
        mv.visitEnd();
        return cw.toByteArray();
    }

    // ============================ 宿主腿 ============================

    /** 宿主形状发现结果（含改写所需全部偏移/索引）。 */
    public static final class HostShape {
        public String grabName, grabDesc;
        public String rgClass, updName;
        public String mcField, mcFieldType, rgField;
        public String thisName;
        public int cpCount, cpEnd;
        public int regionStart; // 改写区绝对文件偏移（ALOAD arg 处）
        public int regionLen;   // 恒 5
        public int classIdxX;   // 原 methodref 的 class 索引（新 methodref 复用）
        public int nameIdxFU, descIdxV; // cp 内现有 Utf8 索引（0=缺，改写时追加）
    }

    private static int u1(byte[] b, int p) {
        return b[p] & 0xFF;
    }

    private static int u2(byte[] b, int p) {
        return (b[p] & 0xFF) << 8 | b[p + 1] & 0xFF;
    }

    private static int s2(byte[] b, int p) {
        return (short) u2(b, p);
    }

    private static int u4(byte[] b, int p) {
        return (b[p] & 0xFF) << 24 | (b[p + 1] & 0xFF) << 16 | (b[p + 2] & 0xFF) << 8
                | b[p + 3] & 0xFF;
    }

    /** 指令长度表（JVMS 6.5；0=变长/放弃：switch/wide）。 */
    private static final int[] SIZE = new int[256];
    static {
        java.util.Arrays.fill(SIZE, 1);
        int[] two = {0x10, 0x12, 0x15, 0x16, 0x17, 0x18, 0x19, 0x36, 0x37, 0x38, 0x39, 0x3A, 0xA9, 0xBC};
        for (int op : two) {
            SIZE[op] = 2;
        }
        SIZE[0x11] = 3;
        SIZE[0x13] = 3;
        SIZE[0x14] = 3;
        for (int op = 0x99; op <= 0xA8; op++) {
            SIZE[op] = 3;
        }
        for (int op = 0xB2; op <= 0xB8; op++) {
            SIZE[op] = 3;
        }
        SIZE[0x84] = 3;
        SIZE[0xBB] = 3;
        SIZE[0xBD] = 3;
        SIZE[0xC0] = 3;
        SIZE[0xC1] = 3;
        SIZE[0xC6] = 3;
        SIZE[0xC7] = 3;
        SIZE[0xB9] = 5;
        SIZE[0xBA] = 5;
        SIZE[0xC5] = 4;
        SIZE[0xC8] = 5;
        SIZE[0xC9] = 5;
        SIZE[0xAA] = 0;
        SIZE[0xAB] = 0;
        SIZE[0xC4] = 0;
    }

    /** 宿主形状发现（grab 法唯一 + 链唯一 + 守卫；失败=null）。 */
    public static HostShape hostShape(byte[] b) {
        if (b == null || b.length < 10 || u4(b, 0) != 0xCAFEBABE) {
            return null;
        }
        int cpCount = u2(b, 8);
        int[] tag = new int[cpCount];
        int[] e1 = new int[cpCount];
        int[] e2 = new int[cpCount];
        int[] uOff = new int[cpCount];
        int[] uLen = new int[cpCount];
        int p = 10;
        try {
            for (int i = 1; i < cpCount; i++) {
                int t = u1(b, p);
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
                    case 7: case 8: case 16: case 19: case 20:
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
        } catch (IndexOutOfBoundsException bad) {
            return null;
        }
        final int cpEnd = p;
        String thisName = utf(b, uOff, uLen, e1[u2(b, cpEnd + 2)]);
        // "mc_map_" String 常量索引
        int sIdx = -1;
        for (int i = 1; i < cpCount; i++) {
            if (tag[i] == 1 && "mc_map_".equals(utf(b, uOff, uLen, i))) {
                for (int j = 1; j < cpCount; j++) {
                    if (tag[j] == 8 && e1[j] == i) {
                        sIdx = j;
                        break;
                    }
                }
                break;
            }
        }
        if (sIdx < 0) {
            return null;
        }
        // 现有目标 Utf8（改写期免追加）
        int nameIdxFU = 0, descIdxV = 0;
        for (int i = 1; i < cpCount; i++) {
            if (tag[i] != 1) {
                continue;
            }
            String u = utf(b, uOff, uLen, i);
            if (NEW_METHOD.equals(u)) {
                nameIdxFU = i;
            } else if ("()V".equals(u)) {
                descIdxV = i;
            }
        }
        int q = cpEnd + 6; // access/this/super 后
        q += 2 + 2 * u2(b, q); // interfaces
        int n = u2(b, q);
        q += 2;
        for (int i = 0; i < n; i++) { // fields
            q += 6;
            int ac = u2(b, q);
            q += 2;
            for (int a = 0; a < ac; a++) {
                q += 6 + u4(b, q + 2);
            }
        }
        n = u2(b, q);
        q += 2;
        HostShape found = null;
        int grabN = 0;
        for (int mi = 0; mi < n; mi++) {
            q += 2;
            String mName = utf(b, uOff, uLen, u2(b, q));
            String mDesc = utf(b, uOff, uLen, u2(b, q + 2));
            q += 4;
            int ac = u2(b, q);
            q += 2;
            for (int a = 0; a < ac; a++) {
                int anIdx = u2(b, q);
                int len = u4(b, q + 2);
                if ("Code".equals(utf(b, uOff, uLen, anIdx))) {
                    int codeLen = u4(b, q + 6 + 4);
                    int codeStart = q + 6 + 8;
                    Walk w = walk(b, codeStart, codeLen, codeStart + codeLen,
                            tag, e1, e2, uOff, uLen, thisName, sIdx);
                    if (w == null) {
                        continue; // 含 wide/未定义码的方法不作 grab 候选（grab 法若含 wide 则整件放弃=found 空）
                    }
                    if (w.hasLdc) {
                        grabN++;
                        if (grabN > 1 || w.sites.size() != 1) {
                            return null;
                        }
                        found = w.shape;
                        found.grabName = mName;
                        found.grabDesc = mDesc;
                    }
                }
                q += 6 + len;
            }
        }
        if (found == null || grabN != 1) {
            return null;
        }
        found.thisName = thisName;
        found.cpCount = cpCount;
        found.cpEnd = cpEnd;
        found.nameIdxFU = nameIdxFU;
        found.descIdxV = descIdxV;
        return found;
    }

    private static final class Walk {
        boolean hasLdc;
        List<int[]> sites = new ArrayList<int[]>(); // {argOffRel, invOffRel, mrefIdx}
        List<Integer> targets = new ArrayList<Integer>();
        List<int[]> bounds = new ArrayList<int[]>();
        HostShape shape; // 仅链唯一时填
    }

    /** grab 码全走：ldc 边界判定 + 链形采集 + 分支/异常表边界收集。 */
    private static Walk walk(byte[] b, int codeStart, int codeLen, int etPos,
                             int[] tag, int[] e1, int[] e2, int[] uOff, int[] uLen,
                             String thisName, int sIdx) {
        Walk w = new Walk();
        int q = etPos;
        if (q + 2 > b.length) {
            return null;
        }
        int etn = u2(b, q);
        q += 2;
        for (int i = 0; i < etn; i++) {
            w.bounds.add(new int[]{u2(b, q), u2(b, q + 2), u2(b, q + 4)});
            q += 8;
        }
        int[] prevOff = new int[4];
        int[] prevOp = new int[4];
        for (int i = 0; i < 4; i++) {
            prevOp[i] = -1;
        }
        int pc = 0;
        while (pc < codeLen) {
            int op = u1(b, codeStart + pc);
            int size;
            if (op == 0xAA) {
                int np = pc + 1;
                while (np % 4 != 0) {
                    np++;
                }
                int lo = u4(b, codeStart + np + 4);
                int hi = u4(b, codeStart + np + 8);
                w.targets.add(pc + u4(b, codeStart + np));
                for (int i = 0; i <= hi - lo; i++) {
                    w.targets.add(pc + u4(b, codeStart + np + 12 + 4 * i));
                }
                size = np + 12 + 4 * (hi - lo + 1) - pc;
            } else if (op == 0xAB) {
                int np = pc + 1;
                while (np % 4 != 0) {
                    np++;
                }
                int nPairs = u4(b, codeStart + np + 4);
                w.targets.add(pc + u4(b, codeStart + np));
                for (int i = 0; i < nPairs; i++) {
                    w.targets.add(pc + u4(b, codeStart + np + 8 + 8 * i));
                }
                size = np + 8 + 8 * nPairs - pc;
            } else {
                size = SIZE[op];
                if (size == 0) {
                    return null; // wide/未定义=放弃
                }
                if ((op >= 0x99 && op <= 0xA8) || op == 0xC6 || op == 0xC7) {
                    w.targets.add(pc + s2(b, codeStart + pc + 1));
                }
                if ((op == 0x12 && u1(b, codeStart + pc + 1) == sIdx)
                        || (op == 0x13 && u2(b, codeStart + pc + 1) == sIdx)) {
                    w.hasLdc = true;
                }
            }
            if (op == 0xB6) {
                int idx = u2(b, codeStart + pc + 1);
                if (idx > 0 && idx < tag.length && tag[idx] == 10) {
                    int nt = e2[idx];
                    if (nt > 0 && nt < tag.length && tag[nt] == 12) {
                        String desc = utf(b, uOff, uLen, e2[nt]);
                        // holder 位容 aload 短形（0211-2327/0218-0011=aload_0）；arg 位恒 0x19 双字节
                        if (isNonclientRefVoid(desc)
                                && (prevOp[3] == 0x19 || (prevOp[3] >= 0x2A && prevOp[3] <= 0x2D))
                                && prevOp[2] == 0xB4
                                && prevOp[1] == 0xB4 && prevOp[0] == 0x19) {
                            // {ALOAD arg off, GF rgField off, GF mcField off, INVOKEVIRTUAL off, mref}
                            w.sites.add(new int[]{prevOff[0], prevOff[1], prevOff[2], pc, idx});
                        }
                    }
                }
            }
            for (int i = 3; i > 0; i--) {
                prevOp[i] = prevOp[i - 1];
                prevOff[i] = prevOff[i - 1];
            }
            prevOp[0] = op;
            prevOff[0] = pc;
            pc += size;
        }
        if (w.sites.size() != 1) {
            return w;
        }
        // 链语义校验（两跳字段 owner/desc 对榫）
        int[] site = w.sites.get(0);
        int argRel = site[0];
        int gfRg = site[1];
        int gfMc = site[2];
        int invRel = site[3];
        int mIdx = site[4];
        int clsX = e1[mIdx];
        String xName = utf(b, uOff, uLen, e1[clsX]);
        String name = utf(b, uOff, uLen, e1[e2[mIdx]]);
        int f1 = u2(b, codeStart + gfRg + 1); // GETFIELD rgField
        int f2 = u2(b, codeStart + gfMc + 1); // GETFIELD mcField
        if (f1 <= 0 || f1 >= tag.length || tag[f1] != 9
                || f2 <= 0 || f2 >= tag.length || tag[f2] != 9) {
            return w;
        }
        String f1Owner = utf(b, uOff, uLen, e1[e1[f1]]);
        String f1Desc = utf(b, uOff, uLen, e2[e2[f1]]);
        String f2Owner = utf(b, uOff, uLen, e1[e1[f2]]);
        String f2Desc = utf(b, uOff, uLen, e2[e2[f2]]);
        String t = stripL(f2Desc);
        if (xName == null || !xName.equals(stripL(f1Desc)) || t == null
                || !t.equals(f1Owner) || !thisName.equals(f2Owner)) {
            return w;
        }
        // 守卫：分支目标/异常表边界落开区间 (argRel, invRel+3)
        int rEnd = invRel + 3;
        for (Integer t2 : w.targets) {
            if (t2 > argRel && t2 < rEnd) {
                return w;
            }
        }
        for (int[] bd : w.bounds) {
            for (int v : bd) {
                if (v > argRel && v < rEnd) {
                    return w;
                }
            }
        }
        HostShape h = new HostShape();
        h.rgClass = xName;
        h.updName = name;
        h.mcField = utf(b, uOff, uLen, e1[e2[f2]]);
        h.mcFieldType = t;
        h.rgField = utf(b, uOff, uLen, e1[e2[f1]]);
        h.regionStart = codeStart + argRel;
        h.regionLen = rEnd - argRel; // 恒 5
        h.classIdxX = clsX;
        w.shape = h;
        return w;
    }

    private static String stripL(String desc) {
        return desc != null && desc.length() > 2 && desc.charAt(0) == 'L'
                && desc.charAt(desc.length() - 1) == ';'
                ? desc.substring(1, desc.length() - 1) : null;
    }

    /** 是否 (Lp;)V 且 p ∈ net/minecraft/ 但 ∉ net/minecraft/client/。 */
    static boolean isNonclientRefVoid(String desc) {
        String p = singleRefParam(desc);
        return p != null && p.startsWith("net/minecraft/") && !p.startsWith("net/minecraft/client/");
    }

    private static String utf(byte[] b, int[] uOff, int[] uLen, int idx) {
        if (idx <= 0 || idx >= uOff.length || uLen[idx] == 0) {
            return "";
        }
        return new String(b, uOff[idx], uLen[idx], java.nio.charset.StandardCharsets.UTF_8);
    }

    /** 宿主改写：cp 尾追加 + 区域原位等长替换（其余字节逐位不动）。 */
    public static byte[] hostRewrite(byte[] b, HostShape h) {
        ByteArrayOutputStream add = new ByteArrayOutputStream();
        int nameIdx = h.nameIdxFU;
        int descIdx = h.descIdxV;
        int next = h.cpCount;
        if (nameIdx == 0) {
            nameIdx = next++;
            writeUtf8(add, NEW_METHOD);
        }
        if (descIdx == 0) {
            descIdx = next++;
            writeUtf8(add, "()V");
        }
        int nt = next++;
        add.write(12);
        add.write(nameIdx >> 8);
        add.write(nameIdx & 0xFF);
        add.write(descIdx >> 8);
        add.write(descIdx & 0xFF);
        int mref = next++;
        add.write(10);
        add.write(h.classIdxX >> 8);
        add.write(h.classIdxX & 0xFF);
        add.write(nt >> 8);
        add.write(nt & 0xFF);
        if (mref > 0xFFFF) {
            return null;
        }
        byte[] extra = add.toByteArray();
        ByteArrayOutputStream out = new ByteArrayOutputStream(b.length + extra.length);
        out.write(b, 0, 8);
        out.write(mref + 1 >> 8);
        out.write(mref + 1 & 0xFF);
        out.write(b, 10, h.cpEnd - 10);
        out.write(extra, 0, extra.length);
        int rs = h.regionStart;
        int re = rs + h.regionLen;
        out.write(b, h.cpEnd, rs - h.cpEnd);
        out.write(0xB6);
        out.write(mref >> 8);
        out.write(mref & 0xFF);
        for (int i = rs + 3; i < re; i++) {
            out.write(0x00); // NOP 补齐等长
        }
        out.write(b, re, b.length - re);
        return out.toByteArray();
    }

    private static void writeUtf8(ByteArrayOutputStream out, String s) {
        byte[] data = s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        out.write(1);
        out.write(data.length >> 8);
        out.write(data.length & 0xFF);
        out.write(data, 0, data.length);
    }
}
