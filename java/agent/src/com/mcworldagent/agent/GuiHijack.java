package com.mcworldagent.agent;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.mcworldagent.agent.modules.earlyinfdev.ReimplSave;
import com.mcworldagent.storage.SaveAssemble;

/**
 * [L-48c] GUI 存盘劫持腿（账本 §24 v3 定稿兑现，era 六件专属=0327 起整套删除）。
 * 第四通道：独立于命令信封的 GUI 触发面，与 §22 共用落盘核心
 * （save=saveExport→SaveAssemble 直写 saves/WorldN，load=saveImport 换 provider）。
 *
 * 劫持点两刀（全在 c.e=GuiLoadLevel 本屏，c.p GuiNameLevel 随 REPLACE 弃体死亡）：
 *   1. GUI_SCREEN=c.e.e_()V（updateScreen）ENTRY → onScreenTick：首帧一次性
 *      喂五槽假数据（setLevels 假数据腿，§24 v3①——原网络线程竞态改游戏线程喂）、
 *      空槽文案="- empty -"（用户判决=0327 GuiSelectWorld 语义；喂 "-" 借基类
 *      setLevels 自带 enabled=false 腿，喂完覆写文本）、button[5] FileDialog 腿
 *      隐藏（v3③，EDT 问题全链消失）。
 *   2. GUI_ACTION=c.e.a(c.r)V（actionPerformed）REPLACE → onAction：槽 0-4 分接
 *      save/load（save 屏=GuiSaveLevel 子类同钩，c.o 不覆写 actionPerformed 实锤；
 *      k 门/死服务器逻辑/n 一次性全随原方法体弃——本 handler 自持门禁）；
 *      Cancel=回父屏；button[5] 永不可达。
 *
 * 槽语义（FIXED NAME 判决，§24 LOAD 侧）：World1~5 固定名，占用探测=
 * saves/WorldN/level.dat 可读 + Data.MCA.Version==本代（T.versionId；
 * [L-48f 翻案] Origin=噪声流来源非代际，判别键改 Version）。
 * save 槽=冲突永不覆盖（Origin 他代/无 Origin 0327 原生件=预警改题不写）；
 * load 槽=占用即可读（无 MCA 段=静默跳过重放，L-48b 先例；他代件=撕裂预警照读）。
 *
 * 形制对齐（§24 进度屏判决）：save="Saving level"+"Writing.."（Indev 串史回魂，
 * client.a 两腿=a=displayProgressMessage(title)/b=displayLoadingString 自绘，
 * 0313 字节码实锤）；单次 drain 内跑完（立即模式，多 tick 分批=闪烁弃）。
 * 条腿=九查/十查终审挂起（无宿主），不承诺。
 *
 * 结构发现零新表槽（§39⑩ 先例）：屏类字母已在 hookSpecs（GUI_SCREEN/GUI_ACTION
 * 目标类名），其余全实例形状——mc 字段=类型含 displayGuiScreen 形状方法的引用字段、
 * controlList=唯一 List 字段、title=名序首个 String 字段（"Save level" 判屏别）、
 * 按钮 id=名序首 int、visible=button[5] 假/Cancel 真的布尔判别（initGui 后天然形制）。
 * 形状不符一律响亮停用（GUI_HIJACK_DISABLED，屏回原死 UI=与改前无差）。
 *
 * [Band 0 分支，账本 §129] mclevel 五槽钉件（McLevelCodec.active() 门）走独立腿：
 * GUI_SCREEN 钩目标=GuiScreen 基类 updateScreen（0114=b.g.d()V）=全屏回调，
 * 先按 GUI_ACTION hookSpec 类名过滤（b.e 及其子类 b.n 才处理）；喂钮=每帧找
 * id==5 死钮置 visible/enabled=true（原生文本 "Save file.../Load file..." 不动
 * =复活原生死钮非造字，§106③注记纪律仍适用：FileDialog 选径=agent 扩展形态）；
 * 点击 id5=JFileChooser（**独立线程弹窗+游戏线程 drain**——b0w114b 活窗翻案：
 * 游戏线程直调 showXDialog=对话框永不绘制+整窗冻死，原「阻塞可接受」判决作废；
 * 世界读写仍留游戏帧）→ McLevelCodec save/loadAndEnter；id6=Cancel 回父屏
 * （原腿语义复刻）；id0-4=原网络 listmaps 腿随 REPLACE 弃体死亡=吞。
 * 五槽未钉代（era/0223+）恒走旧腿=零行为变化。
 */
public final class GuiHijack {

    private GuiHijack() {
    }

    /** 停用门：任何一次异常=永久惰性（屏回退原死 UI，绝不打崩渲染循环=HUD 先例）。 */
    private static volatile boolean broken;
    /** 已喂过的屏实例（同屏每帧仅 apply，新屏全量）。 */
    private static volatile Object lastFed;

    // ---- 形状缓存 ----
    // [L-48f CCE 实锤 138478ms] 必须**按屏类**缓存：save 屏 c.o 解析出的 setLevels
    // 覆写体（Method declaring=c.o）invoke 在 c.e 实例=IllegalArgumentException
    // (ClassCastException) 整屏 DISABLED。era 两屏类父子各解一份；shape=最近喂屏的
    // （仅 doSave/doLoad 进度屏腿用，loadingScreenF 解自 Minecraft 类与屏类无关）。
    private static volatile Shape shape;
    private static final java.util.IdentityHashMap<Class<?>, Shape> shapes =
            new java.util.IdentityHashMap<Class<?>, Shape>();

    static final class Shape {
        Field mcF;              // c.i.b (Minecraft)
        Method showScreen;      // Minecraft.a(GuiScreen)V displayGuiScreen
        Field ctrlF;            // c.i.e controlList (List)
        Field titleF;           // c.e.a (String 屏题)
        Field parentF;          // c.e.i (父屏)
        Method setLevels;       // c.e.a(String[])V
        Field btnIdF;           // c.r.b
        Field btnTextF;         // c.r.a
        Field btnVisibleF;      // c.r.d
        Field btnEnabledF;      // [L-56] c.r.c=常灰腿目标（三约束钉中 visible 后=另一 boolean）
        Field loadingScreenF;   // Minecraft.p (client.a)
        Method lsrTitle;        // client.a.a(String)V displayProgressMessage
        Method lsrLine;         // client.a.b(String)V displayLoadingString
        Field mcDataDirF;       // Minecraft.z (File)
        Method createWorld;     // [L-48i] Minecraft.a(IIII)V 空界 stub=载体进界腿
        Method loadWorld;       // [L-5x] Minecraft.a(World)V=0325 载体退路进界腿（LOAD_WORLD 钩目标法）
        Class<?> worldClass;    // [L-5x] World 类（public 无参构造=new 瞬态空界）
        Field canvasF;          // [§129 Band 0] Minecraft 的 java.awt.Canvas 字段=JFileChooser 父窗
    }

    private static final String SAVE_TITLE = "Save level";    private static final String EMPTY_TEXT = "- empty -";
    private static final int SLOTS = 5;

    // ---------------- 钩入口（游戏线程） ----------------

    /** GUI_SCREEN 注入腿：updateScreen 每帧压制喂（sidecar 回包盖不赢=时序免疫）。 */
    public static void onScreenTick(Object screen) {
        if (broken || screen == null) {
            return;
        }
        try {
            tick(screen);
        } catch (Throwable t) {
            disabled(t);
        }
    }

    /** GUI_ACTION 注入腿（REPLACE 全权）：槽点击分接 + Cancel 回父屏。 */
    public static void onAction(Object screen, Object button) {
        if (broken || screen == null || button == null) {
            return;
        }
        try {
            act(screen, button);
        } catch (Throwable t) {
            disabled(t);
        }
    }

    private static void disabled(Throwable t) {
        broken = true;
        MCAHooks.log("GUI_HIJACK_DISABLED " + t);
    }

    // ---------------- 喂屏腿 ----------------
    //
    // [L-48f 每帧压制] legacyfix-attic sidecar 复活 listmaps.jsp=网络线程回包
    // 随时调 setLevels 覆盖五槽（活体 "not discriminable" 竞态实锤）。劫持面不抢
    // 时序=持续压制：apply 每帧重喂（纯反射零 IO），probe 1s 节流刷盘态。

    private static void feed(Object screen) throws Exception {
        Shape s = shapes.get(screen.getClass());
        if (s == null) {
            s = discover(screen);
            shapes.put(screen.getClass(), s);
        }
        shape = s;
        List<?> btns = (List<?>) s.ctrlF.get(screen);
        if (s.btnIdF == null) {
            resolveButtonFields(s, btns);
        }
        Object mc = s.mcF.get(screen);
        File saves = new File((File) s.mcDataDirF.get(mc), "saves");
        savesDir.put(screen, saves);
        probeAndApply(screen, s, true);
        if (savesDir.size() > 8) {
            // [L-62 NPE 修复] 旧腿 clear 把**当前屏**条目一并清光：tick() 同屏路径
            // 只重算局部 saves 不回写 savesDir → 第 9+ 个屏实例点击腿
            // new File(null,...)=NPE（活体 GuiHijack:349 栈实锤）→ 整劫持面
            // 永久 DISABLED。清账必须保留当前屏两份条目。
            boolean[][] cur = slotState.get(screen);
            savesDir.clear();
            slotState.clear();
            savesDir.put(screen, saves);
            if (cur != null) {
                slotState.put(screen, cur);
            }
        }
    }

    /** 每帧腿：新屏=立即 probe+apply；同屏=1s 节流重 probe，否则仅重 apply。 */
    private static void tick(Object screen) throws Exception {
        if (McLevelCodec.active()) {
            tickBand0(screen);
            return;
        }
        Shape s = shapes.get(screen.getClass());
        if (s == null || screen != lastFed) {
            feed(screen);
            lastFed = screen;
            return;
        }
        long now = System.currentTimeMillis();
        boolean reprobe = now - lastProbeMs >= 1000L;
        if (reprobe) {
            lastProbeMs = now;
        }
        probeAndApply(screen, s, reprobe);
    }

    private static volatile long lastProbeMs;

    private static void probeAndApply(Object screen, Shape s, boolean reprobe) throws Exception {
        boolean[][] st = slotState.get(screen);
        boolean forced = st == null; // [L-48j] delete 后强制重 probe 标记
        if (st == null || reprobe) {
            Object mc = s.mcF.get(screen);
            File saves = new File((File) s.mcDataDirF.get(mc), "saves");
            boolean[] exists = new boolean[SLOTS];
            boolean[] ours = new boolean[SLOTS];
            for (int i = 0; i < SLOTS; i++) {
                String[] probe = probeSlot(new File(saves, "World" + (i + 1)));
                exists[i] = probe != null;
                ours[i] = probe != null && VersionRegistry.current().versionId.equals(probe[0]);
            }
            st = new boolean[][] { exists, ours };
            slotState.put(screen, st);
            if (reprobe || forced) { // 强制重 probe（delete 后）也须记账=盘态可复盘
                MCAHooks.log("GUI_FEED save=" + isSaveScreen(s, screen) + " slots="
                        + bits(exists) + " ours=" + bits(ours) + " saves="
                        + saves.getAbsolutePath());
            }
        }
        apply(screen, s, st);
    }

    /** 压制腿（每帧）：setLevels 假数据+空槽文本+[5] 处置，盖掉网络线程任何回包。 */
    private static void apply(Object screen, Shape s, boolean[][] st) throws Exception {
        boolean[] exists = st[0];
        boolean isSave = isSaveScreen(s, screen);
        List<?> btns = (List<?>) s.ctrlF.get(screen);
        // 喂 setLevels 假数据腿：占用="WorldN"，空="-"（基类 setLevels 对 "-"
        // 置 enabled=false——load 屏空槽天然不可点；save 屏 c.o.setLevels 不动
        // enabled=构造默认全可点，写空槽=建世界 ✓）。
        String[] names = new String[SLOTS];
        for (int i = 0; i < SLOTS; i++) {
            names[i] = exists[i] ? "World" + (i + 1) : "-";
        }
        s.setLevels.invoke(screen, (Object) names);
        // 空槽文本覆写="- empty -"（用户判决：0327 GuiSelectWorld 语义）。
        for (int i = 0; i < SLOTS; i++) {
            if (!exists[i]) {
                s.btnTextF.set(btnAt(btns, i), EMPTY_TEXT);
            }
        }
        // button[5] 处置（L-48f 三级稳健 + [L-48j] Delete World 改挂）：
        // REPLACE onAction 已让 FileDialog/EDT 腿死亡=零危害。save 屏维持弃用
        // [L-56 用户判决改常灰态] 旧两代形制皆废：压隐腿（d=false）=0325 活体
        // 整钮消失（L-55 bug 报）、"(off)" 改文=造字非 era 惯用法。**终形制=
        // enabled=false 常灰态**——用户实证参照=标题屏 "Play tutorial level"
        // （Notch 原生惯用法 initGui `get(2).enabled=false`，0325 c.r 绘制体
        // 同腿：钮面纹理行 46+0*20、文本 0xA0A000，活体可读）。原生文本不动；
        // 可见性=c.o.setLevels 每帧 get(5).d=true 背书零额外码；点击=原生命中测
        // 试 if(!c) return false + REPLACE 吞 id=5 双闸。UNDISCRIMINABLE 退化窗
        // （enabled 不可解）维持 "(off)" 改文腿。load 屏 [5]=**Delete World
        // 入口**（用户判决 §41=0327 语义+零新对象）——文本随三击状态机：
        // idle "Delete World" → 选靶 "pick a slot" → CONFIRM "WorldN? again!"。
        if (isSave) {
            if (s.btnEnabledF != null) {
                s.btnEnabledF.set(btnAt(btns, SLOTS), Boolean.FALSE);
            } else {
                s.btnTextF.set(btnAt(btns, SLOTS), "Save file... (off)");
            }
        } else {
            // [L-48k 0327 确认屏移植，用户判决] 选靶后进**确认态**（非再点同槽）：
            // 屏题 "Are you sure you want to delete WorldN?" + [5]=Yes! Delete +
            // Cancel=No（0327 GuiConfirmWorldDelete 的 Yes/No 双按钮体验，同屏
            // 状态机零新对象兑现）。No=解除回 idle（屏留开）；Yes=执行。
            Integer arm = armState.get(screen);
            String dt;
            if (arm == null) {
                dt = "Delete World";
            } else if (arm.intValue() < 0) {
                dt = "Delete: pick a slot";
            } else {
                dt = "Yes! Delete World" + (arm.intValue() + 1);
            }
            s.btnTextF.set(btnAt(btns, SLOTS), dt);
            if (arm != null && arm.intValue() >= 0) {
                s.btnTextF.set(btnAt(btns, SLOTS + 1), "No");
            } else {
                s.btnTextF.set(btnAt(btns, SLOTS + 1), "Cancel");
            }
        }
    }

    // [L-48j] Delete 三击状态机（判决=同屏状态机零新屏零新对象）：屏→null=idle /
    // -1=选靶 ARM / 0..4=CONFIRM 待再点同槽执行。原屏题暂存供解除还原。
    private static final java.util.IdentityHashMap<Object, Integer> armState =
            new java.util.IdentityHashMap<Object, Integer>();
    private static final java.util.IdentityHashMap<Object, String> armTitle =
            new java.util.IdentityHashMap<Object, String>();

    private static final java.util.IdentityHashMap<Object, boolean[][]> slotState =
            new java.util.IdentityHashMap<Object, boolean[][]>();
    private static final java.util.IdentityHashMap<Object, File> savesDir =
            new java.util.IdentityHashMap<Object, File>();

    private static Object btnAt(List<?> btns, int i) throws Exception {
        return btns.get(i);
    }

    /** [L-62] savesDir 自愈腿：条目缺失（清账/reset 窗）=按 shape 重算回写，
     *  点击腿绝不再走 new File(null)=NPE 打死整面（双保险）。 */
    private static File savesFor(Object screen, Shape s, Object mc) throws Exception {
        File d = savesDir.get(screen);
        if (d == null) {
            d = new File((File) s.mcDataDirF.get(mc), "saves");
            savesDir.put(screen, d);
        }
        return d;
    }

    /** level.dat 探针：可读+Data 在 → {Origin 或 ""}；不可读/缺 → null。 */
    private static String[] probeSlot(File dir) {
        File ld = new File(dir, "level.dat");
        if (!ld.isFile()) {
            return null;
        }
        try {
            byte[] gz = readAll(ld);
            NbtCodec.Root r = NbtCodec.readGz(gz);
            Object root = r.value;
            if (!(root instanceof Map)) {
                return null;
            }
            Object data = ((Map<?, ?>) root).get("Data");
            if (!(data instanceof Map)) {
                return null;
            }
            // [L-48f ours 判别翻案] MCA.Origin=噪声流来源（streamOrigin=Perlin 类名，
            // L-48b 语义）≠代际 ID——旧版拿它比 versionId 恒 false=自己刚存的槽在 save
            // 屏被当 foreign 永拒（活体 ours=00000 实锤）。代际键=Version（SaveAssemble
            // 新写）；无 Version=旧 MCA 件/他生态件=foreign 保守预警。
            Object mca = ((Map<?, ?>) data).get("MCA");
            String version = mca instanceof Map ? str(((Map<?, ?>) mca).get("Version")) : "";
            return new String[] { version };
        } catch (Throwable t) {
            return null;
        }
    }

    // ---------------- 点击腿 ----------------

    private static void act(Object screen, Object button) throws Exception {
        if (McLevelCodec.active()) {
            actBand0(screen, button);
            return;
        }
        Shape s = shapes.get(screen.getClass());
        if (s == null) {
            return; // 未喂过=未劫持，静默（REPLACE 已弃原腿，宁可不响应）
        }
        int id = s.btnIdF.getInt(button);
        Object mc = s.mcF.get(screen);
        boolean isSave = isSaveScreen(s, screen);
        boolean[][] st = slotState.get(screen);
        if (id > SLOTS) {
            if (id == SLOTS + 1) { // Cancel/No：确认态=解除回 idle（屏留开，
                // 0327 No 语义）；选靶态=解除；idle=回父屏（原腿语义复刻）。
                Integer armc = armState.get(screen);
                disarm(s, screen);
                if (armc != null) {
                    MCAHooks.log("GUI_DELETE_NO");
                    return;
                }
                Object parent = s.parentF.get(screen);
                s.showScreen.invoke(mc, new Object[] { parent });
            }
            return; // save 屏 button[5] 已弃用，理论不可达
        }
        if (id == SLOTS) {
            // [L-48k] load 屏 [5] 状态机路由（save 屏不可达=已压隐，双保险）：
            // idle→选靶 ARM；选靶→解除（取消）；**确认态=Yes! 执行**。
            if (isSave) {
                return;
            }
            Integer arm = armState.get(screen);
            if (arm != null && arm.intValue() >= 0) {
                disarm(s, screen);
                slotState.remove(screen); // 下帧 reprobe 刷盘态
                final File dirRef = new File(savesFor(screen, s, mc),
                        "World" + (arm.intValue() + 1));
                final Shape sRef = s;
                final Object screenRef = screen;
                MCAHooks.submit(new Runnable() {
                    public void run() {
                        String refuse = doDelete(dirRef);
                        if (refuse == null) {
                            return; // 成功=下帧 reprobe 自然刷槽（既有腿）
                        }
                        // [L-62d 拒删回显]（账本 §62，活体"拒删时无提示"）：旧腿
                        // 三处拒因只进 log=静默失败。屏留开态回写屏题=可见提示；
                        // 屏已弃/字段不可写=静默（绝不打崩 drain 腿）。
                        try {
                            sRef.titleF.set(screenRef, "Delete refused: " + refuse);
                        } catch (Throwable ignore) {
                        }
                    }
                });
            } else if (arm != null) {
                disarm(s, screen);
                MCAHooks.log("GUI_DELETE_DISARM");
            } else {
                armTitle.put(screen, str(s.titleF.get(screen)));
                armState.put(screen, Integer.valueOf(-1));
                s.titleF.set(screen, "Load level - delete: pick a slot");
                MCAHooks.log("GUI_DELETE_ARM");
            }
            return;
        }
        File dir = new File(savesFor(screen, s, mc), "World" + (id + 1));
        Integer arm = armState.get(screen);
        if (arm != null && !isSave) {
            // Delete 态槽点击（[L-48k]）：选靶→进 0327 确认屏态；确认态点槽=换靶
            // （重新进确认，执行只认 Yes）。空槽/忽略态不变。
            if (st != null && st[0][id]) {
                armState.put(screen, Integer.valueOf(id));
                s.titleF.set(screen, "Are you sure you want to delete World"
                        + (id + 1) + "?");
                MCAHooks.log("GUI_DELETE_TARGET slot=" + (id + 1));
            }
            return; // 空槽点击在 ARM 态=忽略（target 不变）
        }
        if (isSave) {
            if (st != null && st[0][id] && !st[1][id]) {
                // 冲突永不覆盖（§24 v3②）：预警改屏题，屏留开。
                s.titleF.set(screen, SAVE_TITLE + " - World" + (id + 1) + " foreign, kept");
                MCAHooks.log("GUI_SAVE_REJECT dir=" + dir.getName() + " foreign origin");
                return;
            }
            s.showScreen.invoke(mc, new Object[] { null }); // 关屏回游戏（v3 补正：save 执行期刷进度屏）
            final Object mcRef = mc;
            final File dirRef = dir;
            final int slot = id;
            MCAHooks.submit(new Runnable() {
                public void run() {
                    doSave(mcRef, dirRef, slot);
                }
            });
        } else {
            if (st == null || !st[0][id]) {
                return; // 空槽（enabled=false 理论不可达，双保险）
            }
            s.showScreen.invoke(mc, new Object[] { null });
            final Object mcRef = mc;
            final File dirRef = dir;
            final boolean foreign = !st[1][id];
            MCAHooks.submit(new Runnable() {
                public void run() {
                    doLoad(mcRef, dirRef, foreign);
                }
            });
        }
    }

    private static void disarm(Shape s, Object screen) throws Exception {
        armState.remove(screen);
        String t = armTitle.remove(screen);
        if (t != null) {
            s.titleF.set(screen, t);
        }
    }

    /** [L-48j] Delete 执行腿（drain 游戏线程）：保护=**仅拒删当前加载界**
     *  （[L-48k-bugfix] 权威锚=guiLoadedDir（doLoad 记账，captureWorld 换实例即清）；
     *  旁路=World 类 File 字段比对（0618 §1 形制 A=File）。**无 File 字段的代**
     *  （0316 javap 实锤=World 无任何 File 字段）旧腿恒走"check failed"=永拒删
     *  （活体实锤：已去新界仍拒删 World4）；新腿=两锚皆不可判=放行（当前界
     *  无从等于他槽）；删他槽合法=0327 语义，防 provider 悬空只钉当前）；
     *  执行=递归删 saves/WorldN（foreign 件照删=用户对自己盘的自由，三击已确认）。
     *  [L-62d] 返回=null 成功，非 null=拒因/错因短串（act() 回显屏题，绝不再静默）。 */
    private static String doDelete(File dir) {
        try {
            if (dir.equals(MCAHooks.guiLoadedDir)) {
                MCAHooks.log("GUI_DELETE_REJECT dir=" + dir.getName()
                        + " is current world (gui-loaded)");
                return "current world";
            }
            Object w = MCAHooks.capturedWorld;
            if (w != null && MCAHooks.guiLoadedDir == null) {
                Field df = firstTyped(w.getClass(), File.class);
                if (df != null) {
                    try {
                        df.setAccessible(true);
                        File cur = (File) df.get(w);
                        if (cur != null && cur.getCanonicalFile()
                                .equals(dir.getCanonicalFile())) {
                            MCAHooks.log("GUI_DELETE_REJECT dir=" + dir.getName()
                                    + " is current world");
                            return "current world";
                        }
                    } catch (Throwable ignore) {
                        // 目录字段读不到=保守拒删（宁可不删不可删错）
                        MCAHooks.log("GUI_DELETE_REJECT dir=" + dir.getName()
                                + " current-world check failed");
                        return "check failed";
                    }
                }
                // df==null=该代 World 无目录字段（0316 形制）：无 GUI 载图记账时
                // 当前界无从比对=放行删他槽（用户判决=仅防删当前界）。
            }
            deleteTree(dir);
            MCAHooks.log("GUI_DELETE_OK dir=" + dir.getAbsolutePath());
            return null;
        } catch (Throwable t) {
            MCAHooks.log("GUI_DELETE_ERROR dir=" + dir.getName() + " " + t);
            return "error " + t;
        }
    }

    private static void deleteTree(File f) {
        if (f.isDirectory()) {
            File[] kids = f.listFiles();
            if (kids != null) {
                for (int i = 0; i < kids.length; i++) {
                    deleteTree(kids[i]);
                }
            }
        }
        if (!f.delete() && f.exists()) {
            throw new RuntimeException("cannot delete " + f.getAbsolutePath());
        }
    }

    /** save 盘写腿（§24 节奏判决=单次 drain 跑完，Writing 屏立即模式自绘）。 */
    private static void doSave(Object mc, File dir, int slot) {
        long t0 = System.currentTimeMillis();
        try {
            Shape s = shape;
            Object world = MCAHooks.capturedWorld;
            if (world == null) {
                MCAHooks.log("GUI_SAVE_ERROR no world captured");
                return;
            }
            // [L-48f 活体实锤 GUI_SAVE_ERROR "export missing/invalid time"] GUI 腿
            // 绕过 CommandChannel=WorldOps.resolve 从未跑（time/spawn Field 只在
            // resolve 内赋值，saveExport 静默跳键）——首用自触发（resolved 幂等短路）。
            WorldOps.resolve(world.getClass());
            progress(s, mc, "Saving level", "Writing..");
            String json = ReimplSave.saveExport(world, false);
            // [L-48e bugfix 活体实锤 GUI_SAVE_ERROR IAE:"size"] MiniJson=信封协议
            // 解析器（4KB 上限+拒数组）装不下 saveExport detail（数百 KB+chunks
            // 数组）——CLI 线同款=SaveAssemble.parse（object/array/string/整数/bool
            // 全支持、无尺寸闸）。
            Map<String, Object> export = SaveAssemble.parse(json);
            long seed = liveSeed(world);
            int n = SaveAssemble.assemble(dir, export, seed);
            MCAHooks.log("GUI_SAVE_OK dir=" + dir.getAbsolutePath() + " chunks=" + n
                    + " seed=" + seed + " ms=" + (System.currentTimeMillis() - t0));
        } catch (Throwable t) {
            MCAHooks.log("GUI_SAVE_ERROR dir=" + dir.getName() + " " + t);
        }
    }

    /** load 注入腿（saveImport 换 provider，§22⑤）。 */
    private static void doLoad(Object mc, File dir, boolean foreign) {
        long t0 = System.currentTimeMillis();
        Shape s = shape;
        try {
            // [L-48i 载体进界腿] 用户活体实锤=旧界内直接换 provider 时渲染器
            // display list 不重建=旧世界地形残留画面。正解=先走原版 Generate
            // new level 链 a(IIII) 同步进瞬时空界（渲染器全量重建+玩家重建，
            // LOAD_WORLD 钩即更 capturedWorld），再把 WorldN 注入**新世界**。
            // [L-5x] 0325 无 a(IIII)=carrierEnter 结构复刻退路（取证判决见 discover 载体段）。
            if (s == null || !carrierEnter(s, mc)) {
                MCAHooks.log("GUI_LOAD_ERROR no carrier");
                return;
            }
            Object world = MCAHooks.capturedWorld;
            if (world == null) {
                MCAHooks.log("GUI_LOAD_ERROR carrier world not captured");
                return;
            }
            WorldOps.resolve(world.getClass()); // 同 doSave：time 回灌 Field 依赖
            progress(s, mc, "Loading level", foreign ? "Reading chunks (foreign!)"
                    : "Reading chunks");
            ReimplSave.saveImport(world, dir);
            MCAHooks.guiLoadedDir = dir; // [L-48k-bugfix] 当前界=此目录（删槽保护锚）
            MCAHooks.log("GUI_LOAD_OK dir=" + dir.getAbsolutePath()
                    + (foreign ? " foreign-origin warned" : "")
                    + " ms=" + (System.currentTimeMillis() - t0));
        } catch (Throwable t) {
            MCAHooks.log("GUI_LOAD_ERROR dir=" + dir.getName() + " " + t);
        } finally {
            // [L-48i2 标题界面回弹修复，用户截图+猜测双双实锤] run() 主循环顶部
            // 守卫字节码：`if (screen==null && theWorld==null) displayGuiScreen(
            // new c.d())`——标题期 theWorld 恒 null，act 关屏→drain 执行的间隙
            // 守卫趁虚立标题界面；且 a(World)V 自身**从不关屏**（字节码无
            // displayGuiScreen，原版 Create! 链=actionPerformed 同帧同步调 a(IIII)
            // 故无隙可乘）。drain 路线必须自收尾：注入完成（成败皆）同帧压
            // displayGuiScreen(null)——此后 theWorld!=null 守卫永不再触发。
            if (s != null) {
                try {
                    s.showScreen.invoke(mc, new Object[] { null });
                } catch (Throwable t) {
                    MCAHooks.log("GUI_LOAD_CLOSE_SKIPPED " + t);
                }
            }
        }
    }

    private static void progress(Shape s, Object mc, String title, String line) {
        if (s == null || s.lsrTitle == null || mc == null) {
            return;
        }
        try {
            Object lsr = s.loadingScreenF.get(mc);
            s.lsrTitle.invoke(lsr, title);
            s.lsrLine.invoke(lsr, line);
        } catch (Throwable t) {
            MCAHooks.log("GUI_PROGRESS_SKIPPED " + t); // 渲染未就绪=串死机制活但 A 门未开，非致命
        }
    }

    /** 活体世界主种子（SaveAssemble seed 必传腿）：World 的 java.util.Random 字段
     *  → Random.seed 直读（存的是 initialScramble 后状态，^MULT 还原 user seed 低
     *  48 位；era 主种子恒 48 位内 ✓）；不符=0L 记账（MCA Streams 才是逐位复现
     *  真身，L-48b；此值仅 level.dat 记账位）。 */
    static long liveSeed(Object world) {
        try {
            for (Class<?> k = world.getClass(); k != null && k != Object.class; k = k.getSuperclass()) {
                for (Field f : k.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) && f.getType() == java.util.Random.class) {
                        f.setAccessible(true);
                        Object rand = f.get(world);
                        if (rand != null) {
                            Field sd = java.util.Random.class.getDeclaredField("seed");
                            sd.setAccessible(true);
                            // JDK8=AtomicLong 载体，JDK9+=long：Number 通吃
                            Object v = sd.get(rand);
                            if (!(v instanceof Number)) {
                                break;
                            }
                            return (((Number) v).longValue() ^ NoiseSeed.MULT) & NoiseSeed.MASK48;
                        }
                    }
                }
            }
        } catch (Throwable t) {
            MCAHooks.log("GUI_SEED_MISS " + t);
        }
        return 0L;
    }

    // ---------------- Band 0 分支（账本 §129，mclevel 五槽钉件） ----------------

    /** GUI_ACTION hookSpec 目标类名缓存（**按名沿类链比对**——Class.forName 缺省
     *  走 agent 装载器看不见游戏类=装载器隔离陷阱，WorldOps forName(…,false,cl)
     *  惯例的同源规避）。 */
    private static volatile String band0ScreenName;

    /** 全屏回调过滤：GUI_SCREEN 钩在 GuiScreen 基类=Game menu/Options 等皆入，
     *  仅 GuiLoadLevel 系处理，其余静默回原 UI。 */
    private static boolean isBand0Screen(Object screen) {
        String want = band0ScreenName;
        if (want == null) {
            String spec = VersionRegistry.current().hookSpecs.get("GUI_ACTION");
            if (spec == null) {
                return false;
            }
            want = spec.split("\\|")[0].replace('/', '.');
            band0ScreenName = want;
        }
        for (Class<?> k = screen.getClass(); k != null && k != Object.class;
                k = k.getSuperclass()) {
            if (want.equals(k.getName())) {
                return true;
            }
        }
        return false;
    }

    /** 对话框线程→游戏线程交接（drain 形制，见 actBand0 id5 注）。 */
    static volatile java.io.File pendingFile;
    static volatile boolean pendingSave;
    private static volatile boolean dialogBusy;

    /** Band 0 喂钮：每帧找 id==5 死钮置 visible/enabled=true（initGui 钉 d=0 压隐
     *  +run() 网络腿随时 setLevels 覆写=每帧压制时序免疫，era feed 同理）。文本不动。 */
    private static void tickBand0(Object screen) throws Exception {
        if (!isBand0Screen(screen)) {
            return;
        }
        Shape s = shapes.get(screen.getClass());
        if (s == null) {
            s = discoverBand0(screen);
            shapes.put(screen.getClass(), s);
            shape = s;
        }
        List<?> btns = (List<?>) s.ctrlF.get(screen);
        if (s.btnIdF == null) {
            resolveButtonFields(s, btns);
        }
        for (int i = 0; i < btns.size(); i++) {
            Object b = btns.get(i);
            if (s.btnIdF.getInt(b) == SLOTS) {
                if (s.btnVisibleF != null) {
                    s.btnVisibleF.setBoolean(b, true);
                }
                if (s.btnEnabledF != null) {
                    s.btnEnabledF.setBoolean(b, true);
                }
            }
        }
        drainBand0(screen, s);
    }

    /** Band 0 点击路由（REPLACE 全权）：id5=JFileChooser 存/载；id6=Cancel 回父屏；
     *  id0-4=原 listmaps.jsp 网络腿随弃体死亡=吞。 */
    private static void actBand0(Object screen, Object button) throws Exception {
        Shape s = shapes.get(screen.getClass());
        if (s == null) {
            if (!isBand0Screen(screen)) {
                return;
            }
            s = discoverBand0(screen);
            shapes.put(screen.getClass(), s);
            shape = s;
        }
        int id = s.btnIdF.getInt(button);
        Object mc = s.mcF.get(screen);
        if (id == SLOTS + 1) {
            Object parent = s.parentF == null ? null : s.parentF.get(screen);
            s.showScreen.invoke(mc, new Object[] { parent });
            return;
        }
        if (id != SLOTS) {
            return;
        }
        if (dialogBusy || pendingFile != null) {
            return; // 对话框在途/待 drain=吞重复点击
        }
        final boolean isSave = isSaveScreen(s, screen);
        java.awt.Component owner = null;
        if (s.canvasF != null) {
            Object cv = s.canvasF.get(mc);
            if (cv instanceof java.awt.Component) {
                owner = (java.awt.Component) cv;
            }
        }
        final java.awt.Component finOwner = owner;
        dialogBusy = true;
        // [§129 b0w114e] Display.setParent(Canvas) 形制（0114 client.d ctor 实锤）
        // =游戏渲染在 Applet 母窗 Canvas 内，owner=Canvas 的对话框被母窗压后侧。
        // watchdog=弹窗后 10s 内每 400ms 把在显 Dialog 抢前+置顶（游戏窗是 Frame
        // 不误伤；对话框关闭后自然停手）。
        final Thread front = new Thread(new Runnable() {
            public void run() {
                try {
                    Thread.sleep(400L);
                    for (int i = 0; i < 25 && dialogBusy; i++) {
                        java.awt.Window[] ws = java.awt.Window.getWindows();
                        for (int j = 0; j < ws.length; j++) {
                            final java.awt.Window w = ws[j];
                            if (w instanceof java.awt.Dialog && w.isShowing()) {
                                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                                    public void run() {
                                        try {
                                            w.setAlwaysOnTop(true);
                                            w.toFront();
                                            w.requestFocus();
                                        } catch (Throwable t) {
                                        }
                                    }
                                });
                            }
                        }
                        Thread.sleep(400L);
                    }
                } catch (Throwable t) {
                }
            }
        }, "mca-dialog-front");
        front.setDaemon(true);
        front.start();
        // [活窗翻案 b0w114b] 游戏线程直调 showXDialog=死锁窗实锤：0114 游戏循环线程
        // 与 AWT 事件派发纠缠（对话框永不绘制+整窗无响应）。改**独立线程弹窗**——
        // 游戏循环不冻；选径落 pending*，由 tickBand0（游戏线程 GUI_SCREEN 每帧腿）
        // drain 执行落盘/回灌（世界读写必须留游戏线程）。
        Thread dlg = new Thread(new Runnable() {
            public void run() {
                try {
                    javax.swing.JFileChooser ch = new javax.swing.JFileChooser();
                    ch.setDialogTitle(isSave ? "Save file..." : "Load file...");
                    ch.setAcceptAllFileFilterUsed(false);
                    ch.addChoosableFileFilter(new javax.swing.filechooser.FileFilter() {
                        public boolean accept(java.io.File f) {
                            return f.isDirectory() || f.getName().toLowerCase().endsWith(".mclevel");
                        }
                        public String getDescription() {
                            return "Minecraft level (*.mclevel)";
                        }
                    });
                    if (isSave) {
                        ch.setSelectedFile(new java.io.File(System.getProperty("user.dir"),
                                "mca-save.mclevel"));
                    } else {
                        // [§139 活窗判决] load 腿缺初始目录=JFileChooser 默认落
                        // documents——与 save 锚点（user.dir=launcher 实例根）对齐。
                        ch.setCurrentDirectory(new java.io.File(System.getProperty("user.dir")));
                    }
                    int r = isSave ? ch.showSaveDialog(finOwner) : ch.showOpenDialog(finOwner);
                    if (r != javax.swing.JFileChooser.APPROVE_OPTION) {
                        MCAHooks.log("GUI_BAND0_FILE_CANCEL save=" + isSave);
                        return;
                    }
                    java.io.File f = ch.getSelectedFile();
                    if (f != null && !f.getName().contains(".")) {
                        f = new java.io.File(f.getParentFile(), f.getName() + ".mclevel");
                    }
                    if (f != null) {
                        pendingSave = isSave;
                        pendingFile = f;
                    }
                } catch (Throwable t) {
                    MCAHooks.log("GUI_BAND0_DIALOG_ERROR " + t);
                } finally {
                    dialogBusy = false;
                }
            }
        }, "mca-mclevel-dialog");
        dlg.setDaemon(true);
        dlg.start();
    }

    /** 游戏线程 drain 腿：对话框线程选径后下一帧执行存/载（pendingFile 交接）。 */
    private static void drainBand0(Object screen, Shape s) throws Exception {
        java.io.File f = pendingFile;
        if (f == null) {
            return;
        }
        pendingFile = null;
        boolean isSave = pendingSave;
        Object mc = s.mcF.get(screen);
        applyBand0File(screen, s, mc, isSave, f);
    }

    /** 选径后落盘/回灌腿（测试缝：无头直驱绕对话框）。进度屏=0114 原生 client.a
     *  （用户判决 §129），串对**语义对齐 era**（用户改判：弃 "Saving as" 混形制）=
     *  save "Saving level"/"Writing.."、load "Loading level"/"Reading.."
     *  （era 原腿 "Reading chunks"=目录流语义，Band 0 单件流去 chunks 尾注）。
     *  成功后关屏回游戏（showScreen(null)=ESC 同腿，载入世界即刻可见）。 */
    static void applyBand0File(Object screen, Shape s, Object mc, boolean isSave,
            java.io.File f) throws Exception {
        progress(s, mc, isSave ? "Saving level" : "Loading level",
                isSave ? "Writing.." : "Reading..");
        if (isSave) {
            String path = McLevelCodec.save(MCAHooks.capturedWorld, f);
            MCAHooks.log("GUI_SAVE_OK mclevel=" + path);
        } else {
            if (s.loadWorld == null) {
                MCAHooks.log("GUI_LOAD_ERROR band0 enter leg missing");
                return;
            }
            String path = McLevelCodec.loadAndEnter(mc, s.loadWorld, f);
            MCAHooks.log("GUI_LOAD_OK mclevel=" + path);
        }
        try {
            s.showScreen.invoke(mc, new Object[] { null });
        } catch (Throwable t) {
            MCAHooks.log("GUI_BAND0_CLOSE_SKIPPED " + t);
        }
    }

    /** Band 0 形状发现：era discover 的 setLevels/mcDataDirF/loadingScreenF/createWorld
     *  硬门不适用（0114 件面缺位=响亮 Rejected 会打死分支）——独立轻腿：mc 字段/
     *  controlList/title/父屏/Canvas 窗/进界腿（findEnterLeg 五槽判别）。 */
    private static Shape discoverBand0(Object screen) throws WorldOps.Rejected {
        Shape s = new Shape();
        Class<?> sc = screen.getClass();
        for (Class<?> k = sc; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : sortedFields(k)) {
                if (f.getType().isPrimitive() || f.getType().getName().startsWith("java.")
                        || s.mcF != null) {
                    continue;
                }
                Method m = showScreenShape(f.getType(), sc);
                if (m != null) {
                    s.mcF = f;
                    s.showScreen = m;
                }
            }
        }
        if (s.mcF == null) {
            throw new WorldOps.Rejected("GuiHijack band0: mc field not found on " + sc.getName());
        }
        s.ctrlF = firstTyped(sc, List.class);
        if (s.ctrlF == null) {
            throw new WorldOps.Rejected("GuiHijack band0: controlList field not found");
        }
        s.titleF = firstStringByName(sc);
        if (s.titleF == null) {
            throw new WorldOps.Rejected("GuiHijack band0: title field not found");
        }
        for (Class<?> k = sc; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && !f.getType().isPrimitive()
                        && f.getType().isAssignableFrom(sc) && !f.getType().equals(sc)) {
                    f.setAccessible(true);
                    s.parentF = f;
                }
            }
        }
        for (Class<?> k = s.mcF.getType(); k != null && k != Object.class && s.canvasF == null;
                k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && f.getType() == java.awt.Canvas.class) {
                    f.setAccessible(true);
                    s.canvasF = f;
                }
            }
        }
        s.loadWorld = McLevelCodec.findEnterLeg(s.mcF.getType(),
                VersionRegistry.current().mclevelBlocksF);
        if (s.loadWorld == null) {
            throw new WorldOps.Rejected("GuiHijack band0: enter leg void a(W)V with "
                    + VersionRegistry.current().mclevelBlocksF + " not found on "
                    + s.mcF.getType().getName());
        }
        s.worldClass = s.loadWorld.getParameterTypes()[0];
        // 进度屏（用户判决 §129=复用原生件+era 串对）：0114 client.a 形制实锤
        // =implements a.b{a(String)上排行, b(String)下排行+全量渲(dirt 底+50px 条),
        // a(int)}——两行视觉序与 era 同（题上/状下），字母映射 a→lsrTitle/b→lsrLine
        // 照抄 era 发现腿零改；F7 存盘腿原生消费（b 触发渲染）。缺位=软缺（progress
        // 静默跳），不硬门。
        for (Class<?> k = s.mcF.getType(); k != null && k != Object.class && s.loadingScreenF == null;
                k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) {
                    continue;
                }
                List<Method> vs = new ArrayList<Method>();
                for (Method m : f.getType().getDeclaredMethods()) {
                    if (!Modifier.isStatic(m.getModifiers()) && m.getReturnType() == void.class
                            && m.getParameterTypes().length == 1
                            && m.getParameterTypes()[0] == String.class) {
                        vs.add(m);
                    }
                }
                if (vs.size() == 2) {
                    vs.sort(new Comparator<Method>() {
                        public int compare(Method a, Method b) {
                            return a.getName().compareTo(b.getName());
                        }
                    });
                    vs.get(0).setAccessible(true);
                    vs.get(1).setAccessible(true);
                    f.setAccessible(true);
                    s.loadingScreenF = f;
                    s.lsrTitle = vs.get(0);
                    s.lsrLine = vs.get(1);
                }
            }
        }
        return s;
    }

    // ---------------- 结构发现 ----------------

    private static Shape discover(Object screen) throws WorldOps.Rejected {
        Shape s = new Shape();
        Class<?> sc = screen.getClass();
        // mc 字段：类型声明「void m(X)V，X 为屏类祖先且 X!=该类型本身」=displayGuiScreen 形状。
        for (Class<?> k = sc; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : sortedFields(k)) {
                if (f.getType().isPrimitive() || f.getType().getName().startsWith("java.")
                        || s.mcF != null) {
                    continue;
                }
                Method m = showScreenShape(f.getType(), sc);
                if (m != null) {
                    s.mcF = f;
                    s.showScreen = m;
                }
            }
        }
        if (s.mcF == null) {
            throw new WorldOps.Rejected("GuiHijack: mc field not found on " + sc.getName());
        }
        s.ctrlF = firstTyped(sc, List.class);
        if (s.ctrlF == null) {
            throw new WorldOps.Rejected("GuiHijack: controlList field not found");
        }
        s.titleF = firstStringByName(sc);
        if (s.titleF == null) {
            throw new WorldOps.Rejected("GuiHijack: title field not found");
        }
        // 父屏字段：屏类（c.e）声明的、类型=屏类祖先的引用字段。
        for (Class<?> k = sc; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && !f.getType().isPrimitive()
                        && f.getType().isAssignableFrom(sc) && !f.getType().equals(sc)) {
                    f.setAccessible(true);
                    s.parentF = f;
                }
            }
        }
        if (s.parentF == null) {
            throw new WorldOps.Rejected("GuiHijack: parent field not found");
        }
        s.setLevels = firstMethod(sc, String[].class);
        if (s.setLevels == null) {
            throw new WorldOps.Rejected("GuiHijack: setLevels method not found");
        }
        s.mcDataDirF = firstTyped(s.mcF.getType(), File.class);
        if (s.mcDataDirF == null) {
            throw new WorldOps.Rejected("GuiHijack: mcDataDir field not found");
        }
        // 载体进界腿（L-48i，用户活体实锤=旧界内换 provider 渲染器不重建）：
        // Minecraft 的 void m(int,int,int,int)（a(IIII) 空界 stub，五件码实锤
        // =Generate new level 同链，渲染器全量重建+玩家重建随原版腿走）。
        for (Class<?> k = s.mcF.getType(); k != null && k != Object.class
                && s.createWorld == null; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                if (!Modifier.isStatic(m.getModifiers()) && m.getReturnType() == void.class
                        && m.getParameterTypes().length == 4) {
                    boolean allInt = true;
                    for (Class<?> p : m.getParameterTypes()) {
                        if (p != int.class) {
                            allInt = false;
                            break;
                        }
                    }
                    if (allInt) {
                        m.setAccessible(true);
                        s.createWorld = m;
                    }
                }
            }
        }
        if (s.createWorld == null) {
            // [L-5x 0325 载体退路，专项取证批判决（账本 §53 载体批）] 旧挂账"建界链
            // =a(String,int)"翻案=javap -c 全量实锤其体仅 `this.M=name` 名字 putfield；
            // 原生 c/e 直载腿=死路（c.e.a(File)=FileInputStream+弃件 client.f（未 start）
            // +d.a(null) 卸界；c.o.a(File)=client.f.a()→a.a.a.a()=进度串+
            // new com.a.a.a() 反盗版陷阱）。真载体=结构复刻 0321 a(IIII) 体
            // （其体 javap 实锤=a(null)+gc+new a.a.c.a()（空类 no-op）+new World()+
            // a(World)V，四参全弃）：0325 a(World)V 与 0321 逐字节同形=全量进界腿
            // （渲染器/引擎/声音重建+gc），且=LOAD_WORLD 钩目标法（六件全有），
            // 钩 ENTRY 天然更 capturedWorld。World 形状=public 无参构造+系内声明
            // Random+List 字段（0325 c/i javap 实锤无 Random=屏基类零假阳）。
            discoverLoadWorld(s);
            if (s.loadWorld == null) {
                throw new WorldOps.Rejected("GuiHijack: carrier void(IIII)/a(World)V not found on "
                        + s.mcF.getType().getName());
            }
        }
        // 进度屏：Minecraft 字段中类型恰含两个 void(String) 方法者（client.a 形状，
        // 0313 字节码实锤 a=title/b=自绘行——名序即语义序）。
        for (Class<?> k = s.mcF.getType(); k != null && k != Object.class && s.loadingScreenF == null;
                k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) {
                    continue;
                }
                List<Method> vs = new ArrayList<Method>();
                for (Method m : f.getType().getDeclaredMethods()) {
                    if (!Modifier.isStatic(m.getModifiers()) && m.getReturnType() == void.class
                            && m.getParameterTypes().length == 1
                            && m.getParameterTypes()[0] == String.class) {
                        vs.add(m);
                    }
                }
                if (vs.size() == 2) {
                    vs.sort(new Comparator<Method>() {
                        public int compare(Method a, Method b) {
                            return a.getName().compareTo(b.getName());
                        }
                    });
                    vs.get(0).setAccessible(true);
                    vs.get(1).setAccessible(true);
                    f.setAccessible(true);
                    s.loadingScreenF = f;
                    s.lsrTitle = vs.get(0);
                    s.lsrLine = vs.get(1);
                }
            }
        }
        if (s.loadingScreenF == null) {
            throw new WorldOps.Rejected("GuiHijack: loadingScreen field not found");
        }
        return s;
    }

    /** [L-5x] 载体进界腿统一入口。0321 系=createWorld a(IIII) 直 invoke（体含
     *  a(null)+new World()+a(World)V，参数弃）。0325 系=结构复刻同体：a(null)
     *  卸旧界（onWorldLoaded null 守卫=不误捕）→ new World() 瞬态空界 →
     *  a(World)V 全量进界（钩更 capturedWorld）。两腿皆缺=false=GUI_LOAD_ERROR
     *  响亮（屏已 DISABLED 理论不可达，双保险）。 */
    static boolean carrierEnter(Shape s, Object mc) throws Exception {
        if (s.createWorld != null) {
            Integer zero = Integer.valueOf(0);
            s.createWorld.invoke(mc, new Object[] { zero, zero, zero, zero });
            return true;
        }
        if (s.loadWorld == null) {
            return false;
        }
        s.loadWorld.invoke(mc, new Object[] { null });
        s.loadWorld.invoke(mc, new Object[] { s.worldClass.newInstance() });
        return true;
    }

    /** [L-5x] 载体退路结构发现：mc 类上 void m(W)V，W=World 形状。 */
    static void discoverLoadWorld(Shape s) {
        for (Class<?> k = s.mcF.getType(); k != null && k != Object.class && s.loadWorld == null;
                k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers()) || m.getReturnType() != void.class
                        || m.getParameterTypes().length != 1) {
                    continue;
                }
                Class<?> p = m.getParameterTypes()[0];
                if (!p.isPrimitive() && !p.getName().startsWith("java.") && hasWorldShape(p)) {
                    m.setAccessible(true);
                    s.loadWorld = m;
                    s.worldClass = p;
                }
            }
        }
    }

    /** World 形状（L-5x）：public 无参构造（new 瞬态空界，0325 g 构造器实锤
     *  含 provider u=a.a.e.b(new a.a.a.b(this)) 全初始化）+ 系内声明 Random 字段
     *  （种子腿）与 List 字段（实体表）。 */
    private static boolean hasWorldShape(Class<?> w) {
        try {
            w.getConstructor();
        } catch (Throwable t) {
            return false;
        }
        boolean rand = false;
        boolean list = false;
        for (Class<?> k = w; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (f.getType() == java.util.Random.class) {
                    rand = true;
                } else if (f.getType() == List.class) {
                    list = true;
                }
            }
        }
        return rand && list;
    }

    /** displayGuiScreen 形状：void m(X)V，X 是屏类祖先（c.i）且非自身。 */
    private static Method showScreenShape(Class<?> mcType, Class<?> screenCls) {
        for (Class<?> k = mcType; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers()) || m.getReturnType() != void.class
                        || m.getParameterTypes().length != 1) {
                    continue;
                }
                Class<?> p = m.getParameterTypes()[0];
                if (p.isAssignableFrom(screenCls) && !p.equals(screenCls)
                        && !p.equals(mcType) && !p.getName().startsWith("java.")) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        return null;
    }

    private static Field firstTyped(Class<?> start, Class<?> type) {
        for (Class<?> k = start; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : sortedFields(k)) {
                if (type.isAssignableFrom(f.getType())) {
                    return f;
                }
            }
        }
        return null;
    }

    private static Field firstStringByName(Class<?> start) {
        List<Field> all = new ArrayList<Field>();
        for (Class<?> k = start; k != null && k != Object.class; k = k.getSuperclass()) {
            all.addAll(Arrays.asList(sortedFields(k)));
        }
        all.sort(new Comparator<Field>() {
            public int compare(Field a, Field b) {
                return a.getName().compareTo(b.getName());
            }
        });
        for (Field f : all) {
            if (f.getType() == String.class) {
                return f;
            }
        }
        return null;
    }

    private static Method firstMethod(Class<?> start, Class<?> paramType) {
        for (Class<?> k = start; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                if (!Modifier.isStatic(m.getModifiers()) && m.getReturnType() == void.class
                        && m.getParameterTypes().length == 1
                        && m.getParameterTypes()[0] == paramType) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        return null;
    }

    private static Field[] sortedFields(Class<?> k) {
        List<Field> fs = new ArrayList<Field>();
        for (Field f : k.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && !f.getType().isPrimitive()) {
                f.setAccessible(true);
                fs.add(f);
            }
        }
        fs.sort(new Comparator<Field>() {
            public int compare(Field a, Field b) {
                return a.getName().compareTo(b.getName());
            }
        });
        return fs.toArray(new Field[0]);
    }

    /** 按钮字段名序钉（首喂 setLevels 前调一次）：id=名序首 int；text=唯一 String；
     *  visible=槽0 假/Cancel 真的布尔判别（0313 initGui 实锤：仅槽按钮 d=0，
     *  button[5]/Cancel 皆构造默认 true/true——首版误设 [5] 隐，活体响亮拒 ✓）。 */
    static void resolveButtonFields(Shape s, List<?> btns) throws Exception {
        Object slot0 = btns.get(0);
        Object cancel = btns.size() > SLOTS + 1 ? btns.get(SLOTS + 1) : null;
        Class<?> bc = slot0.getClass();
        List<Field> ints = new ArrayList<Field>();
        List<Field> strs = new ArrayList<Field>();
        List<Field> bools = new ArrayList<Field>();
        for (Class<?> k = bc; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                f.setAccessible(true);
                if (f.getType() == int.class) {
                    ints.add(f);
                } else if (f.getType() == String.class) {
                    strs.add(f);
                } else if (f.getType() == boolean.class) {
                    bools.add(f);
                }
            }
        }
        Comparator<Field> byName = new Comparator<Field>() {
            public int compare(Field a, Field b) {
                return a.getName().compareTo(b.getName());
            }
        };
        ints.sort(byName);
        strs.sort(byName);
        bools.sort(byName);
        if (ints.isEmpty() || strs.size() != 1 || bools.size() != 2 || cancel == null) {
            throw new WorldOps.Rejected("GuiHijack: button shape ints=" + ints.size()
                    + " strs=" + strs.size() + " bools=" + bools.size());
        }
        s.btnIdF = ints.get(0);
        s.btnTextF = strs.get(0);
        // visible 三约束判别（[L-48f8 幽灵按钮案翻案]）：槽0 假 ∧ Cancel 真 ∧ **[5] 假**。
        // 旧双约束可被 sidecar "-" 回包伪装——基类 setLevels 对 names="-" 置
        // slot.enabled=false/visible=true（c.e 基类腿实锤），enabled 字段恰满足
        // "槽0假+Cancel真"=误钉→压隐腿变禁用腿=disabled 样式幽灵按钮（文本色≈底色）。
        // [5] 的 enabled=构造默认恒真（initGui 尾 get(5).d=0 仅压 visible）→第三约束
        // 永拒 enabled 误钉；回包后全 true 形态=真不可判别→正确退 fallback 改文腿。
        Object btn5 = btnAt(btns, SLOTS);
        for (Field f : bools) {
            if (!f.getBoolean(slot0) && f.getBoolean(cancel) && !f.getBoolean(btn5)) {
                s.btnVisibleF = f;
                // [L-56 常灰腿] bools 恰二元（上方响亮门）——visible 钉中后
                // 另一 boolean=enabled（c.r 形制 c/d 双布尔，无第三布尔可混）。
                s.btnEnabledF = bools.get(0) == f ? bools.get(1) : bools.get(0);
                break;
            }
        }
        // [§129 b0w114e 幽灵按钮翻案] Band 0 三约束失效=槽0 天然 true/true（era
        // 假设"槽0 假"来自 setLevels "-" 喂腿，Band 0 无此腿）。字节码实锤：0114
        // b.p 绘制腿 if(!d)return 认 d、命中测 a(II)Z 只看 c——漏钉 visible 即
        // 不可见仍可点=幽灵。判别三形制：**btn5 与 Cancel 值异且 slot0 与该场
        // 景无涉**——两 boolean 中「btn5≠cancel」者=visible（era 形制下 d 恒满足
        // 且 c 因 [5].enabled 构造恒真=cancel 同值，不误钉；Band 0 形制 c 同值
        // d 异值，恰一异或）。两异/两同=退回三约束原腿再 fallback。
        if (s.btnVisibleF == null) {
            Field diff = null;
            int n = 0;
            for (Field f : bools) {
                if (f.getBoolean(btn5) != f.getBoolean(cancel)) {
                    diff = f;
                    n++;
                }
            }
            if (n == 1) {
                s.btnVisibleF = diff;
                s.btnEnabledF = bools.get(0) == diff ? bools.get(1) : bools.get(0);
            }
        }
        if (s.btnVisibleF == null) {
            MCAHooks.log("GUI_VISIBLE_UNDISCRIMINABLE fallback=text-mark"
                    + " slot0=" + bools.get(0).getBoolean(slot0) + "," + bools.get(1).getBoolean(slot0)
                    + " cancel=" + bools.get(0).getBoolean(cancel) + "," + bools.get(1).getBoolean(cancel)
                    + " btn5=" + bools.get(0).getBoolean(btn5) + "," + bools.get(1).getBoolean(btn5));
        }
    }

    private static byte[] readAll(File f) throws java.io.IOException {
        return java.nio.file.Files.readAllBytes(f.toPath());
    }

    /** 屏别判据=标题串前缀（"Save level" 构造期钉死；reject 改题保留前缀 ✓）。 */
    private static boolean isSaveScreen(Shape s, Object screen) throws Exception {
        Object title = s.titleF.get(screen);
        return title != null && String.valueOf(title).startsWith(SAVE_TITLE);
    }

    private static String bits(boolean[] bs) {
        StringBuilder sb = new StringBuilder();
        for (boolean b : bs) {
            sb.append(b ? '1' : '0');
        }
        return sb.toString();
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString();
    }

    // 测试缝（无头假类注入形状+驱动喂屏/点击，run.ps1 GuiHijackTest）
    static Shape shapeForTest() {
        return shape;
    }

    static void resetForTest() {
        broken = false;
        lastFed = null;
        lastProbeMs = 0L;
        shape = null;
        band0ScreenName = null;
        pendingFile = null;
        pendingSave = false;
        dialogBusy = false;
        shapes.clear();
        slotState.clear();
        savesDir.clear();
        armState.clear();
        armTitle.clear();
    }
}
