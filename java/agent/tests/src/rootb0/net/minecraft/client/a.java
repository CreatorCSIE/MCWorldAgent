package net.minecraft.client;

// Band 0 假进度屏（0114=client.a 形制）：implements a.b{a(String)行/b(String)题/
// a(int)}——台架只记调用不渲 GL（x 门/纹理链弃）。
public final class a {
    public String title;
    public String line;
    public int lastPercent = -999;
    public int renders;

    public void a(String upper) {
        this.title = upper; // 0114 实锤：a(String)→字段 c=上排行（h/2-16）
    }

    public void b(String lower) {
        this.line = lower; // 0114 实锤：b(String)→字段 a=下排行（h/2-8，进度条上方）
        this.renders++; // +触发 a(-1) 全量渲染
    }

    public void a(int percent) {
        this.lastPercent = percent;
    }
}
