package net.minecraft.client.c;

// Fake 0313 GuiButton (c.r): private int e/f/g/i (x,y,w,h), public String a (text),
// public int b (id), public boolean c (enabled), public boolean d (visible).
// Field names/order mirror the real jar (name-order discovery leg).
public class r extends k {
    private int e;
    private int f;
    private int g;
    private int i;
    public String a;
    public int b;
    public boolean c;
    public boolean d;

    public r(int x, int y, int id, String text) {
        this.e = x;
        this.f = y;
        this.b = id;
        this.a = text;
        this.c = true;
        this.d = true;
    }
}
