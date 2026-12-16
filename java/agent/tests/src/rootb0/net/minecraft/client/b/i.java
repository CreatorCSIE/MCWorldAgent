package net.minecraft.client.b;

// [§147] Band 0 假 FontRenderer（0110/0114=client.b.i）：a(String,III)V 绘制腿
// 记账（onHud 反射链 hudDrawM 消费）+ a(String)I 宽度腿。
public class i {
    public static final java.util.List<String> draws = new java.util.ArrayList<String>();

    public int a(String s, int x, int y, int color) {
        draws.add(s + "@" + x + "," + y);
        return s == null ? 0 : s.length();
    }

    public int a(String s) {
        return s == null ? 0 : s.length();
    }
}
