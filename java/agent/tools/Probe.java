// [L-24 probe 批 2026-11-28] jar 特征扫描=无 tiny 件宿主类定位（留案集共用产线腿）。
// 用法: probe <jar>
// 输出候选类:ctor(File,String)V=World 构造腿+同类的 (IIII)Z/(III)I/(Z)V/
// (LNBT;)V 方法签名集——多特征合取=宿主判决（假绿纪律，单特征只列）。
// 仅用 asm core（ClassReader 轻量 visitor，无 tree 依赖）。
package mca.tools;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class Probe {

    public static void main(String[] args) throws Exception {
        ZipFile z = new ZipFile(args[0]);
        for (java.util.Enumeration<? extends ZipEntry> en = z.entries(); en.hasMoreElements();) {
            ZipEntry e = en.nextElement();
            String n = e.getName();
            if (!n.endsWith(".class")) {
                continue;
            }
            final List<String> sigs = new ArrayList<String>();
            final boolean[] ctorWorld = new boolean[1];
            final boolean[] setGet = new boolean[1];
            ClassReader cr = new ClassReader(z.getInputStream(e));
            cr.accept(new ClassVisitor(Opcodes.ASM9) {
                @Override
                public MethodVisitor visitMethod(int access, final String name, final String desc,
                        String sig, String[] ex) {
                    if (name.equals("<init>") && desc.equals("(Ljava/io/File;Ljava/lang/String;)V")) {
                        ctorWorld[0] = true;
                    }
                    if (desc.equals("(IIII)Z") || desc.equals("(Z)V") || desc.equals("(III)I")
                            || desc.equals("(Ljava/lang/String;Ljava/lang/String;)V")
                            || (desc.startsWith("(L") && desc.endsWith(";)V")
                                    && desc.indexOf(';', 2) == desc.length() - 2)) {
                        sigs.add(name + desc);
                    }
                    if (desc.equals("(IIII)Z") && !sigs.contains("@" + name)) {
                        setGet[0] = true;
                    }
                    return null;
                }
            }, 0);
            if (ctorWorld[0] || (setGet[0] && sigs.contains("a(III)I"))) {
                System.out.println((ctorWorld[0] ? "CTOR-FILE " : "SETGET ") + cr.getClassName()
                        + " :: " + sigs);
            }
        }
        z.close();
    }
}
