package net.minecraft.client.c;

import java.util.List;

import net.minecraft.client.d;

// Fake 0313 GuiScreen base (c.i): b=mc, c/d=width/height ints, e=controlList,
// f=paused boolean, g=font. Declared field NAMES mirror the real jar
// (access widened to public for cross-package test driving — GuiHijack reads
// via setAccessible either way; method access flags stay real).
public class i extends k {
    public d b;
    public int c;
    public int d;
    public List e;
    public boolean f;
    public j g;
}
