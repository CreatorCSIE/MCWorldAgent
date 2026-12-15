package net.minecraft.a.b;

import java.util.ArrayList;
import java.util.Random;

// Band 0 假 World（0114=a.b.e 形制）：a/b/c=宽长高、v/w=blocks/data（private byte[]）、
// d/e/f=spawn int、i=Random、j=EntityMap 件（[§144 翻案] 旧注「光源件」误标作废——
// 真 0114 a.b.f javap=d List[] 网格+e 平表+add 腿，worldEntityMapF=j 同槽自洽）、
// q=玩家、x/y=ArrayList（声明型非 List=hasWorldShape 不适用判决的假件复刻）。
// a()V=进界腿尾重建（台架记账 called）；a(Entity)V=spawnEntityM 腿（§144 回灌
// 消费，入平表记账 spawned）。
public final class e {
    public int a;
    public int b;
    public int c;
    private byte[] v;
    private byte[] w;
    public int d;
    public int e;
    public int f;
    public float g;
    public int h;
    private ArrayList<Object> x = new ArrayList<Object>();
    private ArrayList<Object> y = new ArrayList<Object>();
    private int[] z;
    public Random i = new Random();
    private int A;
    public f j;
    public int k;
    public int l;
    public int m;
    public int n = 10079487;
    public int o = 16777215;
    public int p = 16777215;
    public net.minecraft.a.a.c q;
    public boolean r = true;
    public float s = 1.0f;
    public int called;
    public int spawned;

    public byte[] blocksFake() {
        return v;
    }

    public byte[] dataFake() {
        return w;
    }

    public void setBlocks(byte[] blocks, byte[] data) {
        this.v = blocks;
        this.w = data;
    }

    public void a() {
        this.called++;
        if (this.j == null) {
            this.j = new f(this.a, this.c, this.b);
        }
    }

    // spawnEntityM=a (Entity)V（真 0114 javap 形制：单参容纳 Entity 声明型）。
    public void a(net.minecraft.a.a.c ent) {
        this.spawned++;
        if (this.j != null) {
            this.j.e.add(ent);
        }
    }
}
