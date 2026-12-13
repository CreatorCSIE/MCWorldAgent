package net.minecraft.client.b;

import java.util.ArrayList;

// Band 0 假 GuiLoadLevel（0114=b.e 形制）：extends b.g，a=屏题 String（名序首），
// i=父屏，a(String[])V=setLevels，a(p)V=actionPerformed（GUI_ACTION REPLACE 目标）。
public class e extends g {
    public String a = "Load level";
    private g i;
    public boolean j;
    public boolean k;

    public e(g parent) {
        this.i = parent;
    }

    public void a(String[] names) {
        if (this.e == null) {
            this.e = new ArrayList<Object>();
        }
    }

    public void a(p button) {
        // 原网络 listmaps 死腿——台架下恒不被调（REPLACE 全权）。
        throw new IllegalStateException("original actionPerformed body must not run");
    }

    /** initGui 假形制（b0w114e 活体实锤勘正：槽钮 id0-4 "---" **true/true 在显**、
     *  id5 "Load file..." d=false 压隐、id6 Cancel true/true——旧账"槽 d=0"系误读，
     *  活体 resolve 日志 slot0=true,true 定谳）。 */
    public void initGuiFake() {
        this.e = new ArrayList<Object>();
        for (int t = 0; t < 5; t++) {
            p b = new p(10, 20 + t * 24, 200, "---");
            b.b = t;
            this.e.add(b);
        }
        p file = new p(10, 140, 200, "Load file...");
        file.b = 5;
        file.d = false;
        this.e.add(file);
        p cancel = new p(10, 170, 200, "Cancel");
        cancel.b = 6;
        this.e.add(cancel);
    }

    public g parentFake() {
        return i;
    }
}
