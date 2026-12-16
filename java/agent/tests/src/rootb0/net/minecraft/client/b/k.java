package net.minecraft.client.b;

// [§147] Band 0 假 GuiIngame（0110/0114=client.b.k 直证形制）：
// ctor(Minecraft,int,int) 三参+render a()V public final（access 17 单 RETURN）。
public final class k {
    private final net.minecraft.client.d c;
    public int renders;

    public k(net.minecraft.client.d mc, int w, int h) {
        this.c = mc;
    }

    public final void a() {
        this.renders++;
    }

    public net.minecraft.client.d mcFake() {
        return c;
    }
}
