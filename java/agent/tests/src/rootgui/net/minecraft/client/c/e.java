package net.minecraft.client.c;

import java.io.File;
import java.util.List;

// Fake 0313 GuiLoadLevel (c.e) — field/method names, descriptors and access
// flags mirror the real jar (strict-fingerprint + structural-discovery target).
public class e extends i implements Runnable {
    public i i;
    public boolean j;
    public boolean k;
    public String[] l;
    public String m;
    public String a;
    public boolean n;
    public File o;

    // test markers (not in real jar — harmless extras)
    public int ticks;
    public int origAction = -1;
    public int openLevelSlot = -1;

    public e(i p) {
        this.a = "Load level";
        this.i = p;
    }

    // updateScreen (real: polls FileDialog field)
    public final void e_() {
        ticks++;
    }

    public void run() {
    }

    // test entry: network-thread leg calls setLevels from outside the package
    public void setLevelsFake(String[] names) {
        a(names);
    }

    // setLevels — base semantics: "-" disables, all slots visible, [5] visible
    protected void a(String[] names) {
        for (int t = 0; t < 5; t++) {
            r btn = (r) this.e.get(t);
            btn.c = !"-".equals(names[t]);
            btn.a = names[t];
            btn.d = true;
        }
        ((r) this.e.get(5)).d = true;
    }

    // initGui equivalent (real: b()V) — test builds buttons via initGuiFake()
    public void b() {
    }

    public void initGuiFake() {
        for (int t = 0; t < 5; t++) {
            r btn = new r(this.c / 2 - 100, this.d / 6 + t * 24, t, "---");
            btn.d = false;
            this.e.add(btn);
        }
        r file = new r(this.c / 2 - 100, this.d / 6 + 132, 5, "Load file...");
        file.d = false; // 真身实锤：initGui 尾 get(5).d=0（@165-181）
        this.e.add(file);
        this.e.add(new r(this.c / 2 - 100, this.d / 6 + 168, 6, "Cancel"));
    }

    // actionPerformed (REPLACE target) — original body marker
    protected final void a(r btn) {
        this.origAction = btn.b;
    }

    // openLevel(int) (base = close screen; kept for shape fidelity)
    protected void a(int slot) {
        this.openLevelSlot = slot;
    }

    public final void a(int x, int y, float f) {
    }

    protected void a(File f) {
    }
}
