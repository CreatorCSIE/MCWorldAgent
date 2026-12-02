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

    public final void a(i screen) {
        this.shown = screen;
        this.o = screen;
    }
}
