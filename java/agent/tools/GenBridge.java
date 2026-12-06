// [L-65 缺口批三波 2026-12-06] GenBridge v1：无 tiny 邻代继承桥（a1.2.2 带首用）。
// 输入=基准版运行时 JSON（mca-runtime-v1，字母=基准 jar 实形）+ 基准 jar + 目标 jar。
// 机制=宿主派生链（World=public <init>(File,String)V+level.dat 串；Entity=World
// (Lxx;)Z 参型且含 D 字段；EP=EntityLiving 子类且 inventory 字段型含 [L；
// EntityList=(LEntity;)Ljava/lang/String; 宿主；WCM=World ()Lxx; 且 xx 有 (II)Lyy;；
// Gui=(FZII)V 宿主；Item=static [Lself;；ItemStack=InventoryPlayer [L 元素型；
// EntityItem=extends Entity 且 public ItemStack 字段；TE=World (III)Lxx; 返回型；
// IProgress=World (Lxx;)V 参型非 Entity 系）
// → 槽级同形桥：基准槽字母在目标宿主同形存在=OK 继承；否则按归一化 desc+声明序
// 重钉=REPIN；无匹配=MISS。mob 九件=指纹桥（归一化成员多重集+超类指纹递归）。
// 输出=anchor-draft 形 JSON（ops+mobs+hooks）+ 逐槽报告。只建草稿，终账仍走
// 实 jar javap/SlotVerify 复核腿（防声明序假设假绿）。
package mca.tools;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class GenBridge {

    static class Jar {
        Map<String, byte[]> cls = new HashMap<String, byte[]>();
        Map<String, Info> cache = new HashMap<String, Info>();
        Map<String, String> normCache = new HashMap<String, String>();

        Info load(String n) {
            if (cache.containsKey(n)) {
                return cache.get(n);
            }
            byte[] b = cls.get(n);
            if (b == null) {
                cache.put(n, null);
                return null;
            }
            final Info i = new Info();
            i.name = n;
            new ClassReader(b).accept(new ClassVisitor(Opcodes.ASM9) {
                public void visit(int v, int acc, String n2, String s, String sup, String[] it) {
                    i.superName = sup;
                }
                public FieldVisitor visitField(int acc, String n2, String d, String s, Object c) {
                    F f = new F();
                    f.name = n2; f.desc = d; f.access = acc;
                    i.fields.add(f);
                    return null;
                }
                public MethodVisitor visitMethod(int acc, String n2, String d, String s, String[] e) {
                    M m = new M();
                    m.name = n2; m.desc = d; m.access = acc;
                    i.methods.add(m);
                    return null;
                }
            }, 0);
            cache.put(n, i);
            return i;
        }

        /** desc 归一：所有 L 类型→L;（java/lang/String、java/util/List 保留语义标记）。 */
        String norm(String desc) {
            String c = normCache.get(desc);
            if (c != null) {
                return c;
            }
            StringBuilder sb = new StringBuilder();
            int i = 0;
            while (i < desc.length()) {
                char ch = desc.charAt(i);
                if (ch == 'L') {
                    int e = desc.indexOf(';', i);
                    String t = desc.substring(i + 1, e);
                    if (t.equals("java/lang/String")) {
                        sb.append("LS");
                    } else if (t.equals("java/util/List")) {
                        sb.append("LL");
                    } else if (t.startsWith("java/")) {
                        sb.append("LJ");
                    } else {
                        sb.append("L;");
                    }
                    i = e + 1;
                } else if (ch == '[' && i + 1 < desc.length() && desc.charAt(i + 1) == 'L') {
                    int e = desc.indexOf(';', i);
                    sb.append("[L;");
                    i = e + 1;
                } else {
                    sb.append(ch);
                    i++;
                }
            }
            c = sb.toString();
            normCache.put(desc, c);
            return c;
        }
    }

    static class F {
        String name;
        String desc;
        int access;
    }

    static class M {
        String name;
        String desc;
        int access;
    }

    static class Info {
        String name;
        String superName;
        List<F> fields = new ArrayList<F>();
        List<M> methods = new ArrayList<M>();
    }

    static Jar base, target;

    static boolean isKind(String cls, String fname, String fdesc) {
        Info i = base.load(cls);
        if (i == null) {
            return false;
        }
        for (F f : i.fields) {
            if (f.name.equals(fname) && f.desc.equals(fdesc)) {
                return true;
            }
        }
        return false;
    }

    static boolean tHasMethod(String cls, String m, String d) {
        Info i = target.load(cls);
        if (i == null) {
            return false;
        }
        for (M x : i.methods) {
            if (x.name.equals(m) && x.desc.equals(d)) {
                return true;
            }
        }
        return false;
    }

    static boolean tHasField(String cls, String f, String d) {
        Info i = target.load(cls);
        if (i == null) {
            return false;
        }
        for (F x : i.fields) {
            if (x.name.equals(f) && x.desc.equals(d)) {
                return true;
            }
        }
        return false;
    }

    /** 目标类中按归一化 desc 找方法（声明序第 idx 个，0 起）。 */
    static String tFindMethod(String cls, String nd, int idx) {
        Info i = target.load(cls);
        if (i == null) {
            return null;
        }
        int n = 0;
        for (M m : i.methods) {
            if (target.norm(m.desc).equals(nd)) {
                if (n == idx) {
                    return m.name;
                }
                n++;
            }
        }
        return n == 0 ? null : "AMBIG" + n;
    }

    static String tFindField(String cls, String nd, int idx) {
        Info i = target.load(cls);
        if (i == null) {
            return null;
        }
        int n = 0;
        for (F f : i.fields) {
            if (target.norm(f.desc).equals(nd)) {
                if (n == idx) {
                    return f.name;
                }
                n++;
            }
        }
        return n == 0 ? null : "AMBIG" + n;
    }

    /** 基准类中同形 desc 的出现序号。 */
    static int baseIdxMethod(String cls, String letter, String nd) {
        Info i = base.load(cls);
        int n = 0;
        for (M m : i.methods) {
            if (target.norm(m.desc).equals(nd)) {
                if (m.name.equals(letter)) {
                    return n;
                }
                n++;
            }
        }
        return -1;
    }

    static int baseIdxField(String cls, String letter, String nd) {
        Info i = base.load(cls);
        int n = 0;
        for (F f : i.fields) {
            if (target.norm(f.desc).equals(nd)) {
                if (f.name.equals(letter)) {
                    return n;
                }
                n++;
            }
        }
        return -1;
    }

    static String fieldType(Jar j, String cls, String fname) {
        Info i = j.load(cls);
        if (i == null) {
            return null;
        }
        for (F f : i.fields) {
            if (f.name.equals(fname)) {
                return f.desc;
            }
        }
        return null;
    }

    static String firstL(String desc) {
        if (desc == null) {
            return null;
        }
        int s = desc.indexOf('L');
        if (s < 0) {
            return null;
        }
        int e = desc.indexOf(';', s);
        return desc.substring(s + 1, e);
    }

    // ---------- 宿主派生 ----------
    static class Hosts {
        String world, entity, eliving, ep, inv, is, item, elist, eitem, te, wcm, biome, prog, gui;
    }

    static Hosts derive(Jar j, String saveWorldM, String entityLetter, String invF,
            String teGetM, String biomeWcmM, String biomeAtM) {
        Hosts h = new Hosts();
        // World：public <init>(File,String)V
        for (String n : j.cls.keySet()) {
            Info i = j.load(n);
            if (i == null || n.indexOf('/') >= 0) {
                continue;
            }
            boolean ctor = false;
            for (M m : i.methods) {
                if (m.name.equals("<init>") && m.desc.equals("(Ljava/io/File;Ljava/lang/String;)V")
                        && (m.access & Opcodes.ACC_PUBLIC) != 0) {
                    ctor = true;
                }
            }
            if (ctor && new String(j.cls.get(n)).contains("level.dat")) {
                h.world = n;
            }
        }
        h.entity = entityLetter;
        // EP：extends EntityLiving extends Entity 且 inventory 字段
        if (h.entity != null) {
        for (String n : j.cls.keySet()) {
            Info i = j.load(n);
            if (i == null) {
                continue;
            }
            Info sl = j.load(i.superName);
            if (sl == null) {
                continue;
            }
            if (!sl.superName.equals(h.entity)) {
                continue;
            }
            for (F f : i.fields) {
                if (f.name.equals(invF)) {
                    Info iv = j.load(firstL(f.desc));
                    if (iv != null) {
                        for (F g : iv.fields) {
                            if (g.desc.startsWith("[L")) {
                                h.ep = n;
                                h.eliving = i.superName;
                                h.inv = iv.name;
                                h.is = firstL(g.desc);
                            }
                        }
                    }
                }
            }
        }
        }
        // Item：static [Lself;（限短混淆名，防 jorbis 撞车）
        for (String n : j.cls.keySet()) {
            if (n.indexOf('/') >= 0 || n.length() > 3) {
                continue;
            }
            Info i = j.load(n);
            if (i == null) {
                continue;
            }
            for (F f : i.fields) {
                if ((f.access & Opcodes.ACC_STATIC) != 0 && f.desc.equals("[L" + n + ";")) {
                    if (h.item == null) {
                        h.item = n;
                    }
                }
            }
        }
        // EntityList：(LEntity;)Ljava/lang/String;
        for (String n : j.cls.keySet()) {
            Info i = j.load(n);
            if (i == null || n.equals(h.entity)) {
                continue;
            }
            for (M m : i.methods) {
                if (m.desc.equals("(L" + h.entity + ";)Ljava/lang/String;")) {
                    h.elist = n;
                }
            }
        }
        // EntityItem：extends Entity 且 public ItemStack 字段
        if (h.entity != null && h.is != null) {
        for (String n : j.cls.keySet()) {
            Info i = j.load(n);
            if (i == null || !h.entity.equals(i.superName)) {
                continue;
            }
            for (F f : i.fields) {
                if (f.desc.equals("L" + h.is + ";") && (f.access & Opcodes.ACC_PUBLIC) != 0) {
                    h.eitem = n;
                }
            }
        }
        }
        // TE：World (III)Lxx; 返回型
        Info wi = j.load(h.world);
        for (M m : wi.methods) {
            if (m.name.equals(teGetM) && m.desc.startsWith("(III)L") && !m.desc.contains("java")) {
                h.te = firstL(m.desc);
            }
        }
        // WCM：World ()Lxx; 且 xx (II)Lyy;
        for (M m : wi.methods) {
            if (m.name.equals(biomeWcmM) && m.desc.startsWith("()L") && !m.desc.contains("java")) {
                h.wcm = firstL(m.desc);
            }
        }
        if (h.wcm != null) {
            Info ci = j.load(h.wcm);
            for (M m : ci.methods) {
                if (m.name.equals(biomeAtM) && m.desc.startsWith("(II)L") && !m.desc.contains("java")) {
                    h.biome = firstL(m.desc);
                }
            }
        }
        // IProgress：World a(Lxx;)V 参型非 Entity 系
        for (M m : wi.methods) {
            if (m.desc.startsWith("(L") && m.desc.endsWith(";)V") && !m.desc.contains("java")
                    && (h.entity == null || !m.desc.contains(h.entity))
                    && (h.ep == null || !m.desc.contains(h.ep))) {
                h.prog = firstL(m.desc);
            }
        }
        // Gui：public (FZII)V
        for (String n : j.cls.keySet()) {
            Info i = j.load(n);
            if (i == null) {
                continue;
            }
            for (M m : i.methods) {
                if (m.desc.equals("(FZII)V") && (m.access & Opcodes.ACC_PUBLIC) != 0) {
                    h.gui = n;
                }
            }
        }
        return h;
    }

    // ---------- mob 指纹 ----------
    static String fpOf(Jar j, String n, Map<String, String> memo) {
        if (memo.containsKey(n)) {
            return memo.get(n);
        }
        memo.put(n, "CYCLE");
        Info i = j.load(n);
        if (i == null) {
            memo.put(n, "X");
            return "X";
        }
        List<String> parts = new ArrayList<String>();
        for (F f : i.fields) {
            parts.add("f:" + j.norm(f.desc) + ":" + (f.access & 7));
        }
        for (M m : i.methods) {
            parts.add("m:" + j.norm(m.desc) + ":" + (m.access & 7));
        }
        Collections.sort(parts);
        String sup = i.superName == null ? "-" : fpOf(j, i.superName, memo);
        String r = "[" + String.join(",", parts) + "|" + sup + "]";
        memo.put(n, r);
        return r;
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] a) throws Exception {
        if (a.length < 4) {
            System.out.println("usage: GenBridge <baseRuntimeJson> <baseJar> <targetJar> <outJson>");
            System.exit(2);
        }
        base = new Jar();
        loadJar(base, a[1]);
        target = new Jar();
        loadJar(target, a[2]);
        Map<String, Object> rt = J.parse(readAll(new FileInputStream(a[0])));
        Map<String, Object> ops = (Map<String, Object>) rt.get("ops");
        Map<String, Object> mobs = (Map<String, Object>) rt.get("mobs");

        // hooks 串形 "cx|a|(Lps;)V|1|1|ENTRY"
        String[] sw = ((String) ((Map<String, Object>) rt.get("hooks")).get("SAVE_WORLD")).split("\\|");
        Hosts bh = derive(base, sw[1], (String) ops.get("entityClassG"), (String) ops.get("invF"),
                (String) ops.get("teGetM"), (String) ops.get("biomeWcmM"), (String) ops.get("biomeAtM"));
        Hosts th = derive(target, sw[1], null, (String) ops.get("invF"),
                (String) ops.get("teGetM"), (String) ops.get("biomeWcmM"), (String) ops.get("biomeAtM"));
        // target Entity：World a(Lxx;)Z 参型含 D 字段
        Info twi = target.load(th.world);
        for (M m : twi.methods) {
            if (m.desc.startsWith("(L") && m.desc.endsWith(";)Z") && !m.desc.contains("java")) {
                String cand = firstL(m.desc);
                Info ci = target.load(cand);
                boolean hasD = false;
                for (F f : ci.fields) {
                    if (f.desc.equals("D")) {
                        hasD = true;
                    }
                }
                if (hasD && th.entity == null) {
                    th.entity = cand;
                }
            }
        }
        // 重派生 target EP 链（entity 已知）
        th = derive(target, sw[1], th.entity, (String) ops.get("invF"),
                (String) ops.get("teGetM"), (String) ops.get("biomeWcmM"), (String) ops.get("biomeAtM"));
        System.out.println("BASE hosts: " + show(bh));
        System.out.println("TARG hosts: " + show(th));
        // item 类=指纹桥（derive 的 static [Lself; 易撞车）
        th.item = fpFind((String) ops.get("itemClassG"));
        if (th.item != null) {
            System.out.println("ITEM bridge: " + ops.get("itemClassG") + "->" + th.item);
        }

        // 槽位谱：slot -> {hostKind, kind, descMCP}
        Map<String, String[]> spec = new LinkedHashMap<String, String[]>();
        spec.put("setBlockM", new String[]{"W", "m", "(IIII)Z"});
        spec.put("getBlockM", new String[]{"W", "m", "(III)I"});
        spec.put("getMetaM", new String[]{"W", "m", "(III)I"});
        spec.put("getLightM", new String[]{"W", "m", "(III)I"});
        spec.put("teGetM", new String[]{"W", "m", "(III)L;"});
        spec.put("playSoundM", new String[]{"W", "m", "(DDDLSFF)V"});
        spec.put("spawnEntityM", new String[]{"En", "m", "(L;)Z"});
        spec.put("setEntityDeadM", new String[]{"En", "m", "(L;)V"});
        spec.put("entityListM", new String[]{"W", "m", "()LL"});
        spec.put("explodeM", new String[]{"W", "m", "PFX(L;DDDF)"});
        spec.put("saveWorldM", new String[]{"P", "m", "(L;)V"});
        spec.put("difficultyF", new String[]{"W", "f", "I"});
        spec.put("playerListF", new String[]{"W", "f", "LL"});
        spec.put("spawnXF", new String[]{"W", "f", "I"});
        spec.put("spawnYF", new String[]{"W", "f", "I"});
        spec.put("spawnZF", new String[]{"W", "f", "I"});
        spec.put("randSeedF", new String[]{"W", "f", "J"});
        spec.put("worldTimeF", new String[]{"W", "f", "J"});
        spec.put("setMetaSilentM", new String[]{"W", "m", "(IIII)V"});
        spec.put("biomeWcmM", new String[]{"W", "m", "()L;"});
        spec.put("biomeAtM", new String[]{"WC", "m", "(II)L;"});
        spec.put("posXF", new String[]{"En", "f", "D"});
        spec.put("posYF", new String[]{"En", "f", "D"});
        spec.put("posZF", new String[]{"En", "f", "D"});
        spec.put("motXF", new String[]{"En", "f", "D"});
        spec.put("motYF", new String[]{"En", "f", "D"});
        spec.put("motZF", new String[]{"En", "f", "D"});
        spec.put("yawF", new String[]{"En", "f", "F"});
        spec.put("pitchF", new String[]{"En", "f", "F"});
        spec.put("iframesF", new String[]{"En", "f", "I"});
        spec.put("setPosRotM", new String[]{"En", "m", "(DDDFF)V"});
        spec.put("healthF", new String[]{"L", "f", "I"});
        spec.put("invF", new String[]{"P", "f", "L;"});
        spec.put("invMainF", new String[]{"I", "f", "[L;"});
        spec.put("invArmorF", new String[]{"I", "f", "[L;"});
        spec.put("invCurF", new String[]{"I", "f", "I"});
        spec.put("addStackM", new String[]{"I", "m", "(L;)Z"});
        spec.put("isCountF", new String[]{"S", "f", "I"});
        spec.put("isIdF", new String[]{"S", "f", "I"});
        spec.put("isDmgF", new String[]{"S", "f", "I"});
        spec.put("itemsF", new String[]{"ITM", "f", "[L;"});
        spec.put("entityListLookupM", new String[]{"El", "m", "(L;)LS"});
        spec.put("entityClassG", new String[]{"C", "c", null});
        spec.put("entityListClassG", new String[]{"C", "c", null});
        spec.put("itemClassG", new String[]{"FP", "c", null});
        spec.put("itemEntityG", new String[]{"C", "c", null});
        spec.put("blockClassG", new String[]{"C", "c", null});
        spec.put("saveWorldDesc", new String[]{"PR", "d", "(L;)V"});
        spec.put("setPosRotDesc", new String[]{"En", "d", "(DDDFF)V"});

        Map<String, String> hostMap = new HashMap<String, String>();
        hostMap.put("W", bh.world); hostMap.put("WT", th.world);
        hostMap.put("En", bh.entity); hostMap.put("EnT", th.entity);
        hostMap.put("L", bh.eliving); hostMap.put("LT", th.eliving);
        hostMap.put("P", bh.ep); hostMap.put("PT", th.ep);
        hostMap.put("I", bh.inv); hostMap.put("IT", th.inv);
        hostMap.put("S", bh.is); hostMap.put("ST", th.is);
        hostMap.put("T", bh.item); hostMap.put("TT", th.item);
        hostMap.put("El", bh.elist); hostMap.put("ElT", th.elist);
        hostMap.put("Ei", bh.eitem); hostMap.put("EiT", th.eitem);
        hostMap.put("TE", bh.te); hostMap.put("TET", th.te);
        hostMap.put("WC", bh.wcm); hostMap.put("WCT", th.wcm);
        hostMap.put("ITM", bh.item); hostMap.put("ITMT", th.item);
        hostMap.put("B", bh.biome); hostMap.put("BT", th.biome);
        hostMap.put("PR", bh.prog); hostMap.put("PRT", th.prog);
        hostMap.put("G", bh.gui); hostMap.put("GT", th.gui);

        Map<String, String> outOps = new LinkedHashMap<String, String>();
        List<String> report = new ArrayList<String>();
        for (Map.Entry<String, String[]> e : spec.entrySet()) {
            String slot = e.getKey();
            String[] sp = e.getValue();
            Object bv = ops.get(slot);
            if (bv == null) {
                continue;
            }
            if ("c".equals(sp[1])) {
                String bl = (String) bv;
                String tl = null;
                if (slot.equals("entityClassG")) {
                    tl = th.entity;
                } else if (slot.equals("entityListClassG")) {
                    tl = th.elist;
                } else if (slot.equals("itemClassG")) {
                    tl = fpFind(bl);
                } else if (slot.equals("itemEntityG")) {
                    tl = th.eitem;
                } else if (slot.equals("blockClassG")) {
                    tl = fpFind(bl);
                }
                outOps.put(slot, tl);
                report.add("CLASS " + slot + " " + bl + "->" + tl);
                continue;
            }
            if ("d".equals(sp[1])) {
                continue; // desc 槽随字母+类型替换在输出段处理
            }
            String host = hostMap.get(sp[0]);
            String tHost = hostMap.get(sp[0] + "T");
            String bl = (String) bv;
            String nd = sp[2];
            int idx;
            String letter;
            if ("m".equals(sp[1])) {
                Info hi = base.load(host);
                if (nd.startsWith("PFX")) {
                    String pfx = nd.substring(3);
                    int bi = 0, bpos = -1;
                    for (M m : hi.methods) {
                        if (target.norm(m.desc).startsWith(pfx)) {
                            if (m.name.equals(bl)) {
                                bpos = bi;
                            }
                            bi++;
                        }
                    }
                    Info ti = target.load(tHost);
                    int n = 0;
                    letter = null;
                    for (M m : ti.methods) {
                        if (target.norm(m.desc).startsWith(pfx)) {
                            if (n == bpos) {
                                letter = m.name;
                            }
                            n++;
                        }
                    }
                    idx = bpos;
                    nd = pfx + "*(" + n + " targ)";
                } else {
                String bnd = null;
                for (M m : hi.methods) {
                    if (m.name.equals(bl) && target.norm(m.desc).equals(nd)) {
                        bnd = nd;
                    }
                }
                idx = baseIdxMethod(host, bl, nd);
                letter = bnd == null ? null : tFindMethod(tHost, nd, idx);
                }
            } else {
                Info hi = base.load(host);
                String bnd = null;
                for (F f : hi.fields) {
                    if (f.name.equals(bl) && target.norm(f.desc).equals(nd)) {
                        bnd = nd;
                    }
                }
                idx = baseIdxField(host, bl, nd);
                letter = bnd == null ? null : tFindField(tHost, nd, idx);
            }
            if (letter == null) {
                letter = bl; // 同字母直验（归一化形）
                boolean ok = "m".equals(sp[1]) ? tHasNormMethod(tHost, bl, nd)
                        : tHasNormField(tHost, bl, nd);
                report.add((ok ? "OK   " : "MISS ") + slot + " @" + tHost + " " + bl + " " + nd);
                if (!ok) {
                    outOps.put(slot, null);
                    continue;
                }
            } else if (letter.equals(bl)) {
                report.add("OK   " + slot + " @" + tHost + " " + bl + " " + nd + " (same)");
            } else {
                report.add("REPIN " + slot + " @" + tHost + " " + bl + "->" + letter + " " + nd + " idx=" + idx);
            }
            outOps.put(slot, letter);
        }
        // 语义腿复核（目标 jar 实形）：pos/mot/yaw/pitch via (DDDFF)V 参数槽追踪；health via LDC "Health"
        String[] yp = tSemanticYawPitch(th.entity, (String) ops.get("setPosRotM"));
        report.add("SEM yawF=" + (yp == null ? "?" : yp[0]) + " table=" + outOps.get("yawF"));
        report.add("SEM pitchF=" + (yp == null ? "?" : yp[1]) + " table=" + outOps.get("pitchF"));
        report.add("SEM posX=" + (yp == null ? "?" : yp[2]) + " table=" + outOps.get("posXF"));
        report.add("SEM posY=" + (yp == null ? "?" : yp[3]) + " table=" + outOps.get("posYF"));
        report.add("SEM posZ=" + (yp == null ? "?" : yp[4]) + " table=" + outOps.get("posZF"));
        if (yp != null) {
            String[] mm = tSemanticMot(th.entity, yp[4]);
            report.add("SEM mot=" + (mm == null ? "?" : mm[0] + "/" + mm[1] + "/" + mm[2])
                    + " table=" + outOps.get("motXF") + "/" + outOps.get("motYF") + "/" + outOps.get("motZF"));
        }
        String sh = tSemanticHealth(th.eliving);
        report.add("SEM healthF=" + sh + " table=" + outOps.get("healthF"));

        // desc 槽
        outOps.put("saveWorldDesc", "(L" + th.prog + ";)V");
        outOps.put("setPosRotDesc", "(DDDFF)V");

        // mobs：EntityList 字符串表桥（键=基准表反查）+ 指纹兜底
        Map<String, String> smBase = scanStrings(base, bh.elist);
        Map<String, String> smTarg = scanStrings(target, th.elist);
        System.out.println("STRBASE " + smBase);
        System.out.println("STRTARG " + smTarg);
        Map<String, String> outMobs = new LinkedHashMap<String, String>();
        for (Map.Entry<String, Object> e : mobs.entrySet()) {
            String bl = (String) e.getValue();
            String tl = null;
            for (Map.Entry<String, String> se : smBase.entrySet()) {
                if (bl.equals(se.getValue()) && smTarg.containsKey(se.getKey())) {
                    tl = smTarg.get(se.getKey());
                    report.add("MOB " + e.getKey() + " " + bl + "->" + tl + " (str:" + se.getKey() + ")");
                    break;
                }
            }
            if (tl == null && "mob".equals(e.getKey())) {
                // EntityCreature 兜底=pig 祖先链中 super==EntityMob(目标) 者
                String pigT = smTarg.get("Pig");
                // EntityCreature=super(super(pig))：基准侧自证（on→?→fb）后同构迁移
                Info bi0 = base.load((String) mobs.get("pig"));
                Info bi1 = bi0 == null ? null : base.load(bi0.superName);
                boolean chainOk = bi1 != null && bi1.superName.equals(bl);
                String mobT = null;
                Info ai0 = pigT == null ? null : target.load(pigT);
                Info ai1 = (ai0 == null || ai0.superName == null) ? null : target.load(ai0.superName);
                if (chainOk && ai1 != null) {
                    mobT = ai1.superName;
                }
                String cur = null;
                report.add("MOB mob chainOk=" + chainOk + " pigT=" + pigT);
                if (mobT != null && target.load(mobT) != null) {
                    tl = mobT;
                }
                StringBuilder ch = new StringBuilder();
                while (cur != null) {
                    Info ci = target.load(cur);
                    if (ci == null) {
                        break;
                    }
                    ch.append(cur).append("<-");
                    if (cur.equals(mobT)) {
                        break;
                    }
                    if (mobT != null && mobT.equals(ci.superName)) {
                        tl = cur;
                        break;
                    }
                    cur = ci.superName;
                }
                report.add("MOB mob fb->" + tl + " (chain pig=" + pigT + " mob=" + mobT + " up=" + ch + ")");
            }
            if (tl == null) {
                tl = fpFind(bl);
                report.add("MOB " + e.getKey() + " " + bl + "->" + tl + " (fp)");
            }
            outMobs.put(e.getKey(), tl);
        }

        // hooks
        String saveL = outOps.get("saveWorldM");
        String hudL = null;
        Info gi = target.load(th.gui);
        for (M m : gi.methods) {
            if (m.desc.equals("(FZII)V")) {
                hudL = m.name;
            }
        }
        StringBuilder hooks = new StringBuilder();
        hooks.append("{\"SAVE_WORLD\":\"").append(th.world).append("|").append(saveL)
                .append("|(L").append(th.prog).append(";)V|1|1|ENTRY\",");
        hooks.append("\"WORLD_CTOR\":\"").append(th.world)
                .append("|<init>|(Ljava/io/File;Ljava/lang/String;)V|1|1|ENTRY\",");
        hooks.append("\"LOAD_WORLD\":\"net/minecraft/client/Minecraft|@LOAD@|1|1|EXIT\",");
        hooks.append("\"RUN_TICK\":\"net/minecraft/client/Minecraft|@TICK@|()V|1|1|ENTRY\",");
        hooks.append("\"HUD_RENDER\":\"").append(th.gui).append("|").append(hudL)
                .append("|(FZII)V|1|1|EXIT\"}");

        // Minecraft 腿：LOAD_WORLD=(Lcw;LS;L;)V 找字母+EP 参型核对；RUN_TICK=public ()V
        Info mc = target.load("net/minecraft/client/Minecraft");
        String loadM = null, loadDesc = null, tickM = null;
        for (M m : mc.methods) {
            if (m.desc.equals("(L" + th.world + ";Ljava/lang/String;L" + th.ep + ";)V")) {
                loadM = m.name;
                loadDesc = m.desc;
            }
            if (m.desc.equals("()V") && (m.access & Opcodes.ACC_PUBLIC) != 0 && m.name.length() <= 2) {
                if (tickM == null) {
                    tickM = m.name;
                }
            }
        }
        hooks = new StringBuilder(hooks.toString().replace("@LOAD@",
                (loadM == null ? "?" : loadM) + "|" + (loadDesc == null ? "(L" + th.world + ";Ljava/lang/String;L" + th.ep + ";)V" : loadDesc))
                .replace("@TICK@", tickM == null ? "?" : tickM));

        // 输出草稿
        StringBuilder sb = new StringBuilder();
        sb.append("{\n  \"schema\": \"mca-bridge-v1\",\n");
        sb.append("  \"base\": \"").append(rt.get("versionId")).append("\",\n");
        sb.append("  \"ops\": {");
        List<String> ks = new ArrayList<String>(outOps.keySet());
        boolean first = true;
        for (String k : ks) {
            if (outOps.get(k) == null) {
                continue;
            }
            if (!first) {
                sb.append(",");
            }
            first = false;
            sb.append("\n    \"").append(k).append("\": \"").append(outOps.get(k)).append("\"");
        }
        sb.append("\n  },\n  \"mobs\": {");
        first = true;
        for (String k : outMobs.keySet()) {
            if (outMobs.get(k) == null) {
                continue;
            }
            if (!first) {
                sb.append(",");
            }
            first = false;
            sb.append("\n    \"").append(k).append("\": \"").append(outMobs.get(k)).append("\"");
        }
        sb.append("\n  },\n  \"hooks\": ").append(hooks).append(",\n");
        sb.append("  \"hosts\": ").append(jsonHosts(th)).append("\n}\n");
        FileOutputStream fo = new FileOutputStream(a[3]);
        fo.write(sb.toString().getBytes("UTF-8"));
        fo.close();
        for (String r : report) {
            System.out.println(r);
        }
        System.out.println("WROTE " + a[3]);
    }

    static boolean tHasNormMethod(String cls, String m, String nd) {
        Info i = target.load(cls);
        if (i == null) {
            return false;
        }
        for (M x : i.methods) {
            if (x.name.equals(m) && target.norm(x.desc).equals(nd)) {
                return true;
            }
        }
        return false;
    }

    static boolean tHasNormField(String cls, String f, String nd) {
        Info i = target.load(cls);
        if (i == null) {
            return false;
        }
        for (F x : i.fields) {
            if (x.name.equals(f) && target.norm(x.desc).equals(nd)) {
                return true;
            }
        }
        return false;
    }

    static String rebase(String nd, Map<String, String> hostMap) {
        return nd; // 归一化 desc 直验走 norm 路径时忽略（保守：仅同形检查用）
    }

    static String[] tSemanticYawPitch(String entity, String mname) {
        final String[] hit = new String[5];
        final int[] pend = new int[]{-1};
        byte[] b = target.cls.get(entity);
        if (b == null) {
            return null;
        }
        new ClassReader(b).accept(new ClassVisitor(Opcodes.ASM9) {
            public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] e) {
                if (!"(DDDFF)V".equals(d)) {
                    return null;
                }
                return new MethodVisitor(Opcodes.ASM9) {
                    public void visitVarInsn(int op, int v) {
                        pend[0] = (op == Opcodes.FLOAD && (v == 7 || v == 8)) ? v
                                : (op == Opcodes.DLOAD && (v == 1 || v == 3 || v == 5)) ? v : -1;
                    }
                    public void visitFieldInsn(int op, String o, String fn, String fd) {
                        if (op == Opcodes.PUTFIELD && o.equals(entity)) {
                            if ("F".equals(fd)) {
                                if (pend[0] == 7 && hit[0] == null) {
                                    hit[0] = fn;
                                } else if (pend[0] == 8 && hit[1] == null) {
                                    hit[1] = fn;
                                }
                            } else if ("D".equals(fd)) {
                                if (pend[0] == 1 && hit[2] == null) {
                                    hit[2] = fn;
                                } else if (pend[0] == 3 && hit[3] == null) {
                                    hit[3] = fn;
                                } else if (pend[0] == 5 && hit[4] == null) {
                                    hit[4] = fn;
                                }
                            }
                        }
                        pend[0] = -1;
                    }
                    public void visitInsn(int op) {
                        if (op < Opcodes.DUP || op > Opcodes.DUP2_X2) {
                            pend[0] = -1;
                        }
                    }
                };
            }
        }, 0);
        for (int i = 0; i < hit.length; i++) {
            if (hit[i] == null) {
                return null;
            }
        }
        return hit;
    }

    static String[] tSemanticMot(String entity, String posZF) {
        Info i = target.load(entity);
        if (i == null || posZF == null) {
            return null;
        }
        int at = -1;
        for (int k = 0; k < i.fields.size(); k++) {
            if (i.fields.get(k).name.equals(posZF)) {
                at = k;
            }
        }
        if (at < 0) {
            return null;
        }
        String[] out = new String[3];
        int n = 0;
        for (int k = at + 1; k < i.fields.size() && n < 3; k++) {
            if ("D".equals(i.fields.get(k).desc)) {
                out[n++] = i.fields.get(k).name;
            }
        }
        return n == 3 ? out : null;
    }

    static String tSemanticHealth(String living) {
        final boolean[] after = new boolean[1];
        final String[] hit = new String[1];
        byte[] b = target.cls.get(living);
        if (b == null) {
            return null;
        }
        new ClassReader(b).accept(new ClassVisitor(Opcodes.ASM9) {
            public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] e) {
                return new MethodVisitor(Opcodes.ASM9) {
                    public void visitLdcInsn(Object cv) {
                        after[0] = "Health".equals(cv);
                    }
                    public void visitFieldInsn(int op, String o, String fn, String fd) {
                        if (after[0] && op == Opcodes.GETFIELD && "I".equals(fd)) {
                            hit[0] = fn;
                            after[0] = false;
                        } else if (op != Opcodes.GETFIELD) {
                            after[0] = false;
                        }
                    }
                };
            }
        }, 0);
        return hit[0];
    }

    /** EntityList 字符串表扫描：LDC Lcls; 后首个 LDC "Name"=配对（本代字节形）。 */
    static Map<String, String> scanStrings(Jar j, String cls) {
        final Map<String, String> out = new LinkedHashMap<String, String>();
        byte[] b = j.cls.get(cls);
        if (b == null) {
            return out;
        }
        new ClassReader(b).accept(new ClassVisitor(Opcodes.ASM9) {
            public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] e) {
                return new MethodVisitor(Opcodes.ASM9) {
                    String lastType;
                    int gap;
                    public void visitLdcInsn(Object cv) {
                        if (cv instanceof org.objectweb.asm.Type
                                && ((org.objectweb.asm.Type) cv).getSort() == org.objectweb.asm.Type.OBJECT) {
                            lastType = ((org.objectweb.asm.Type) cv).getInternalName();
                            gap = 0;
                        } else if (cv instanceof String && lastType != null && gap <= 2) {
                            if (!out.containsKey((String) cv)) {
                                out.put((String) cv, lastType);
                            }
                            lastType = null;
                        }
                    }
                    public void visitVarInsn(int op, int v) { gap++; }
                    public void visitMethodInsn(int op, String o, String n2, String d2, boolean it) { gap++; }
                    public void visitTypeInsn(int op, String t) { gap++; }
                    public void visitFieldInsn(int op, String o, String n2, String d2) { gap++; }
                    public void visitIntInsn(int op, int v) { gap++; }
                    public void visitInsn(int op) { gap++; }
                };
            }
        }, 0);
        return out;
    }

    static String fpFind(String baseLetter) {
        Map<String, String> memoB = new HashMap<String, String>();
        String want = fpOf(base, baseLetter, memoB);
        String hit = null;
        int n = 0;
        for (String cn : target.cls.keySet()) {
            Map<String, String> memoT = new HashMap<String, String>();
            String f = fpOf(target, cn, memoT);
            if (f.equals(want)) {
                n++;
                hit = cn;
            }
        }
        return n == 1 ? hit : (n == 0 ? null : "AMBIG" + n);
    }

    static String jsonHosts(Hosts h) {
        return "{\"world\":\"" + h.world + "\",\"entity\":\"" + h.entity + "\",\"eliving\":\""
                + h.eliving + "\",\"ep\":\"" + h.ep + "\",\"inv\":\"" + h.inv + "\",\"is\":\""
                + h.is + "\",\"item\":\"" + h.item + "\",\"elist\":\"" + h.elist + "\",\"eitem\":\""
                + h.eitem + "\",\"te\":\"" + h.te + "\",\"wcm\":\"" + h.wcm + "\",\"biome\":\""
                + h.biome + "\",\"prog\":\"" + h.prog + "\",\"gui\":\"" + h.gui + "\"}";
    }

    static String show(Hosts h) {
        return jsonHosts(h);
    }

    static void loadJar(Jar j, String path) throws Exception {
        ZipFile zf = new ZipFile(path);
        java.util.Enumeration<? extends ZipEntry> en = zf.entries();
        while (en.hasMoreElements()) {
            ZipEntry e = en.nextElement();
            if (e.getName().endsWith(".class")) {
                String in = e.getName().substring(0, e.getName().length() - 6);
                j.cls.put(in, readAll(zf.getInputStream(e)));
            }
        }
        zf.close();
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) {
            bo.write(buf, 0, n);
        }
        in.close();
        return bo.toByteArray();
    }

    static final class J {
        private final String s;
        private int i;
        J(String s) { this.s = s; }
        static Map<String, Object> parse(byte[] t) throws java.io.UnsupportedEncodingException {
            J p = new J(new String(t, "UTF-8"));
            p.ws();
            Object v = p.val();
            return (Map<String, Object>) v;
        }
        void ws() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) { i++; } }
        Object val() {
            ws();
            char c = s.charAt(i);
            if (c == '{') { return obj(); }
            if (c == '[') { return arr(); }
            if (c == '"') { return str(); }
            if (c == 't') { i += 4; return Boolean.TRUE; }
            if (c == 'f') { i += 5; return Boolean.FALSE; }
            if (c == 'n') { i += 4; return null; }
            int st = i;
            while (i < s.length() && "+-.0123456789eE".indexOf(s.charAt(i)) >= 0) { i++; }
            return Double.parseDouble(s.substring(st, i));
        }
        Map<String, Object> obj() {
            LinkedHashMap<String, Object> m = new LinkedHashMap<String, Object>();
            i++;
            ws();
            if (s.charAt(i) == '}') { i++; return m; }
            while (true) {
                ws();
                String k = str();
                ws();
                i++;
                m.put(k, val());
                ws();
                char c = s.charAt(i++);
                if (c == '}') { return m; }
            }
        }
        List<Object> arr() {
            List<Object> l = new ArrayList<Object>();
            i++;
            ws();
            if (s.charAt(i) == ']') { i++; return l; }
            while (true) {
                l.add(val());
                ws();
                char c = s.charAt(i++);
                if (c == ']') { return l; }
            }
        }
        String str() {
            i++;
            StringBuilder b = new StringBuilder();
            while (s.charAt(i) != '"') {
                char c = s.charAt(i++);
                if (c == '\\') {
                    char e = s.charAt(i++);
                    if (e == 'n') { b.append('\n'); }
                    else if (e == 'u') { b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; }
                    else { b.append(e); }
                } else {
                    b.append(c);
                }
            }
            i++;
            return b.toString();
        }
    }
}
