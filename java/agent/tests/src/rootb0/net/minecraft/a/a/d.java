package net.minecraft.a.a;

// Band 0 假 EntityLiving/mob 叶（0114=a.a.d=mobs.mob，§142 直证：ctor(World)V +
// setAI a(b)V）。a(FFFFF)V 继承自 c=setPosRot——同名重载判别=单参+isInstance(AILiving)
// 四条件不误中（WorldOps.attachAI §141 判别腿实演）。
public class d extends c {
    public net.minecraft.a.b.e world;
    public b ai;

    public d(net.minecraft.a.b.e w) {
        this.world = w;
    }

    public void a(b ai) {
        this.ai = ai;
    }
}
