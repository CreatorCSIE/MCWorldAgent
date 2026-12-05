package net.minecraft.client;

import java.io.File;

import net.minecraft.client.c.i;

// Fake 0313 Minecraft (client.d): p=loadingScreen, o=currentScreen, z=mcDataDir,
// a(c.i)V=displayGuiScreen (records shown; null=close). Field names mirror jar.
public final class d {
    public int b;
    public int c;
    public volatile boolean A = true;
    public i o;
    public a p;
    public File z;
    public i shown;
    public int carrier; // [L-48i] a(IIII) carrier-entry invocations (real jar: void(IIII) empty-world stub)
    public int unloadCount; // [L-5x] a(g)V null calls (0325 fallback unload leg)
    public net.minecraft.a.a.g loaded; // [L-5x] last non-null world passed to a(g)V

    public final void a(i screen) {
        this.shown = screen;
        this.o = screen;
    }

    // real jar: a(IIII)V = a(null)->gc->new NullSource+new World()->a(World) (Generate new level)
    public final void a(int a, int b, int c, int d) {
        this.carrier++;
    }

    // real jar 0325: a(World)V = LOAD_WORLD hook target = full world-entry leg
    // (renderer/engine/sound rebuild + gc; 0321 a(f)V byte-for-byte same shape)
    public final void a(net.minecraft.a.a.g w) {
        if (w == null) {
            unloadCount++;
        } else {
            loaded = w;
        }
    }
}
