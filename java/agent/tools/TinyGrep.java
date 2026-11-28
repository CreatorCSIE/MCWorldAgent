// [全覆盖批产 2026-11-28] TinyGrep：tiny 命名面探针（MISS 诊断+别名发现通用件）。
// 用法: TinyGrep <client.tiny> <类deobf名子串> <成员deobf名子串(空=全)> [额外desc子串]
// 输出: 类.成员 obf名+obfdesc 全列。
package mca.tools;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class TinyGrep {
    public static void main(String[] a) throws Exception {
        if (a.length < 3) {
            System.out.println("usage: TinyGrep <tiny> <clsSub> <memSub> [descSub]");
            System.exit(2);
        }
        String clsSub = a[1];
        String memSub = a[2];
        String descSub = a.length > 3 ? a[3] : "";
        String curObf = null;
        String curDeobf = null;
        BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(a[0]), "UTF-8"));
        String line;
        List<String> out = new ArrayList<String>();
        while ((line = r.readLine()) != null) {
            if (line.startsWith("c\t")) {
                String[] p = line.split("\t");
                curObf = p.length > 1 ? p[1] : null;
                curDeobf = p.length > 2 ? p[2] : null;
            } else if (curDeobf != null && curDeobf.contains(clsSub)
                    && (line.startsWith("\tf\t") || line.startsWith("\tm\t"))) {
                String[] p = line.split("\t");
                if (p.length < 5) {
                    continue;
                }
                if (p[4].contains(memSub) && p[2].contains(descSub)) {
                    out.add((line.charAt(1) == 'f' ? "F " : "M ") + curDeobf + "." + p[4]
                            + " = " + curObf + "." + p[3] + p[2]);
                }
            }
        }
        r.close();
        for (String s : out) {
            System.out.println(s);
        }
        System.out.println("total=" + out.size());
    }
}
