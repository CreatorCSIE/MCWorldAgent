package net.minecraft.a.a;

// Band 0 假 Entity 基类（0114=a.a.c 形制）：pos f/g/h、mot i/j/k、yaw l 全 float
// （[§144] l=yawF 补钉形制，pitch 不钉=Band 0 无俯仰面）；a(FFFFF)V=setPosRotM
// 腿（0114 javap 实锤五 float 形，§144 回灌腿消费，记账 posRotCalls）。
public abstract class c {
    public float c;
    public float d;
    public float e;
    public float f;
    public float g;
    public float h;
    public float i;
    public float j;
    public float k;
    public float l;
    public int posRotCalls;

    public void a(float x, float y, float z, float yaw, float pitch) {
        this.f = x;
        this.g = y;
        this.h = z;
        this.l = yaw; // 真 0114 字节码实锤：fload 4→putfield l（yaw 第 4 参直写），
                      // 第 5 参弃置恒写 m=0（无俯仰面，§144 取证）
        this.posRotCalls++;
    }
}
