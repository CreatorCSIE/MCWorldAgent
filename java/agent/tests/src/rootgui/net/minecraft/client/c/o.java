package net.minecraft.client.c;

import java.io.File;

// Fake 0313 GuiSaveLevel (c.o extends c.e) — does NOT override actionPerformed
// (single GUI_ACTION hook covers both screens, real-jar fact).
public final class o extends e {
    public int nameLevelSlot = -1;

    public o(i p) {
        super(p);
        this.a = "Save level";
    }

    // setLevels override: text+visible only (no enabled leg — ctor default true)
    protected final void a(String[] names) {
        for (int t = 0; t < 5; t++) {
            r btn = (r) this.e.get(t);
            btn.a = names[t];
            btn.d = true;
        }
        ((r) this.e.get(5)).d = true;
    }

    public final void b() {
        super.b();
        ((r) this.e.get(5)).a = "Save file...";
    }

    // openLevel(int) override — the GuiNameLevel dead leg (REPLACE discards it)
    protected final void a(int slot) {
        this.nameLevelSlot = slot;
    }

    protected final void a(File f) {
    }
}
