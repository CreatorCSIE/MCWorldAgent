package net.minecraft.client.b;

// Band 0 假 GuiSaveLevel（0114=b.n 形制）：extends b.e 不覆写 a(p)V，
// ctor 置题 "Save level"、initGui 尾钮 5 文本改 "Save file..."。
public class n extends e {
    public n(g parent) {
        super(parent);
        this.a = "Save level";
    }

    public void initGuiSaveFake() {
        initGuiFake();
        ((p) this.e.get(5)).a = "Save file...";
    }
}
