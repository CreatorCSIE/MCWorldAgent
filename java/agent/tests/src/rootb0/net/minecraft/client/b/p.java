package net.minecraft.client.b;

// Band 0 假 GuiButton（0114=b.p 形制）：public String a=文本 / int b=id /
// boolean c=enabled / d=visible + private 几何 int e/f/g/i（名序首 int=b=id 腿）。
public class p {
    public String a;
    public int b;
    public boolean c = true;
    public boolean d = true;
    private int e;
    private int f;
    private int g;
    private int i;

    public p(int x, int y, int w, String text) {
        this.e = x;
        this.f = y;
        this.g = w;
        this.a = text;
    }
}
