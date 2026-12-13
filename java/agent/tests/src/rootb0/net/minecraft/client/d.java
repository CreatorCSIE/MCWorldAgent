package net.minecraft.client;

// Band 0 假 Minecraft（0114=client.d 形制）：d=World、D=Canvas（JFileChooser
// 父窗）、a(g)V=displayGuiScreen、a(World)V=LOAD_WORLD 钩目标进界腿。
public class d {
    public net.minecraft.a.b.e d;
    private java.awt.Canvas D;
    public net.minecraft.client.b.g n;
    public net.minecraft.client.a o;
    public int entered;

    public d() {
        this.D = new java.awt.Canvas();
        this.o = new net.minecraft.client.a();
    }

    public void a(net.minecraft.client.b.g screen) {
        this.n = screen;
    }

    public void a(net.minecraft.a.b.e world) {
        this.d = world;
        this.entered++;
        world.a();
    }

    public java.awt.Canvas canvasFake() {
        return D;
    }
}
