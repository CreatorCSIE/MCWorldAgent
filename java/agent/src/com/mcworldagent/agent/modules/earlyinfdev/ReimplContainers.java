package com.mcworldagent.agent.modules.earlyinfdev;

import com.mcworldagent.agent.MCAHooks;
import com.mcworldagent.agent.Transformers;
import com.mcworldagent.agent.VersionRegistry;
import com.mcworldagent.agent.VersionTable;
import com.mcworldagent.agent.WorldOps;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * [E1 工程一] 0227/0313 容器面（账本 §52，spec deferred-era-projects）：
 * TE 登记表全在 agent 侧——两版 World 无 getBlockTileEntity/addTileEntity/TE 集
 * （实 jar javap 复核，取证报告 §3.3 行 179 "World.j=TE 集"系误读：j=worldAccesses、
 * a.a.b=IWorldAccess），TileEntity 基类=空壳零成员，TileEntityChest 类不存在。
 *
 * - chest=Proxy 实现 IInventory(a.b) 27 槽（类不存在=零注入方案，槽按
 *   (name,paramTypes,returnType) 形制分派——a()I 尺寸/c()I 上限撞名靠 invSizeM 区分）。
 * - furnace=直构 TileEntityFurnace(a.a.b.a.b)（隐式无参 ctor，a=ItemStack[3]
 *   b=burn c=burnTotal d=cook，无 tick 无 NBT——烧炼 tick 腿本类自实现）。
 * - GUI 腿=Transformers REPLACE 钩 BlockChest/BlockFurnace.blockActivated
 *   （原版传 null TE 进 GuiChest/GuiFurnace 构造期解引用即 NPE，姊妹仓容器案
 *   §1/§2）→onChestActivate/onFurnaceActivate 供真 IInventory 再 displayGUI*。
 * - 持久化=saveExport tiles 腿→SaveAssemble TileEntities(0415 形)→saveimport 读回。
 *
 * 线程纪律：全游戏线程（REPLACE 注入体=blockActivated 调用栈、tick=onTick、
 * op=drain），无锁。激活门=iinventoryClassG（0227/0313/0316/0320/0321/0325）。
 *
 * [L-57 0316+ 容器接入批，账本 §57] 四版形制分两类：
 * - 0316：容器包 a.a.b.a 仅 {基 a, 炉 b}，无箱类、World/chunk 零 TE 存储——与
 *   0227/0313 完全同路线（Proxy 箱 + 真炉 a.a.b.a.b + agent 登记册 + agent 自烧），
 *   纯数据接入（JSON 槽+钩），本类零改动即活。
 * - 0320/0321/0325：真箱类俱在（chestClassG）→chestHandle 建真实例替代 Proxy；
 *   0320/0321 基类空壳无 d()=仍 agent 自烧；0325 基类带 world+xyz+d()、World.b()
 *   循环 tick 列表→furnaceHandle 经 teAdd 登记后游戏自驱烧炼（nativeSmelt=true，
 *   tick() 跳过 agent smelt，避免双速）。
 */
public final class ReimplContainers {

    private ReimplContainers() {
    }

    private static final VersionTable T = VersionRegistry.current();

    public static boolean active() {
        // [hc30 活窗 0122 实锤] iinventoryClassG 单独作判据过宽：Indev Band C 全带
        // （含高仿 0122=teGetM 缺位表形）都钉它，会把原生 TE 表误拉进 era 重实现路
        // （opGet 踩 idChest=null NPE）。era 登记表面=双槽齐（idChest 仅 0227~0325
        // 八件钉），收紧为合取。
        return T.iinventoryClassG != null && T.idChest != null;
    }

    // world → ("x,y,z" → handle)；chest handle=Object[]{Proxy, Object[27]}，
    // furnace handle=真 TileEntityFurnace 实例。
    private static final Map<Object, Map<String, Object>> TE =
            new IdentityHashMap<Object, Map<String, Object>>();

    public static void onWorldSwitch() {
        TE.clear();
    }

    private static String key(int x, int y, int z) {
        return x + "," + y + "," + z;
    }

    // ---- 惰性反射 ----
    private static volatile boolean resolved;
    private static ClassLoader cl;
    private static Class<?> iiClass;
    private static Class<?> teFurnaceClass;
    private static Class<?> isClass;
    private static Class<?> largeClass;
    private static Constructor<?> largeCtor;
    private static Constructor<?> isCtor2;   // ItemStack(II)V=(id,count)
    private static Field isIdF, isCountF, isDmgF;
    private static Field fStacks, fBurn, fBurnTotal, fCook;
    private static Method getBlock;          // World a(III)I
    private static Method dispChest, dispFurnace;
    // [L-57 原生模式] 0320/0321/0325 真箱类（null=0227/0313/0316 走 Proxy）；
    // teAdd=World.addTileEntity(III,TE)V（仅 0325 用，登记后 World.b() 自驱炉 d() 烧炼）。
    private static Class<?> chestClass;
    private static Field chestStacksF;
    private static Method teAdd;

    private static void resolve(Object world) throws Exception {
        if (resolved) {
            return;
        }
        cl = world.getClass().getClassLoader();
        iiClass = Class.forName(T.iinventoryClassG, false, cl);
        teFurnaceClass = Class.forName(T.tileEntityFurnaceClassG, false, cl);
        isClass = Class.forName(T.itemStackClassG, false, cl);
        largeClass = Class.forName(T.invLargeChestClassG, false, cl);
        largeCtor = largeClass.getConstructor(String.class, iiClass, iiClass);
        isCtor2 = isClass.getConstructor(int.class, int.class);
        isIdF = isClass.getField(T.isIdF);
        isCountF = isClass.getField(T.isCountF);
        isDmgF = isClass.getField(T.isDmgF);
        // TileEntityFurnace 四字段 private（实 jar javap：a=ItemStack[]/b/c/d 皆 private）
        // →getDeclaredField+setAccessible，非 getField。
        fStacks = teFurnaceClass.getDeclaredField(T.furnaceStacksF);
        fStacks.setAccessible(true);
        fBurn = teFurnaceClass.getDeclaredField(T.teBurnF);
        fBurn.setAccessible(true);
        fBurnTotal = teFurnaceClass.getDeclaredField(T.furnaceBurnTotalF);
        fBurnTotal.setAccessible(true);
        fCook = teFurnaceClass.getDeclaredField(T.teCookF);
        fCook.setAccessible(true);
        Class<?> wc = world.getClass();
        getBlock = wc.getMethod(T.teBlockIdM, int.class, int.class, int.class);
        if (T.chestClassG != null) {
            chestClass = Class.forName(T.chestClassG, false, cl);
            chestStacksF = chestClass.getDeclaredField(T.chestStacksF);
            chestStacksF.setAccessible(true);
        }
        if (Boolean.TRUE.equals(T.nativeSmelt) && T.teAddM != null) {
            // World.addTileEntity 声明参数=TE 基类（0325 a.a.c.a.a），非炉子类——
            // getMethod(III,teFurnaceClass) 精确匹配会 NoSuchMethodException。
            // 按 (name, 4 参, 末参 isAssignableFrom(炉类)) 扫描定位。
            for (Method mm : wc.getMethods()) {
                if (T.teAddM.equals(mm.getName()) && mm.getParameterTypes().length == 4
                        && mm.getParameterTypes()[3].isAssignableFrom(teFurnaceClass)) {
                    teAdd = mm;
                    break;
                }
            }
        }
        resolved = true;
    }

    private static int blockId(Object world, int x, int y, int z) throws Exception {
        return ((Integer) getBlock.invoke(world, x, y, z)).intValue();
    }

    // ---- ItemStack 工具 ----

    static Object newStack(int id, int count, int damage) throws Exception {
        Object st = isCtor2.newInstance(Integer.valueOf(id), Integer.valueOf(count));
        if (damage != 0) {
            isDmgF.setInt(st, damage);
        }
        return st;
    }

    // ---- chest Proxy ----

    private static final class ChestHandler implements InvocationHandler {
        final String name;
        final Object[] stacks; // ItemStack[27]

        ChestHandler(String name, Object[] stacks) {
            this.name = name;
            this.stacks = stacks;
        }

        public Object invoke(Object proxy, Method m, Object[] args) throws Throwable {
            String n = m.getName();
            Class<?>[] pt = m.getParameterTypes();
            Class<?> rt = m.getReturnType();
            if (pt.length == 0) {
                if (rt == String.class) {
                    return name;               // getInvName
                }
                if (rt == int.class) {
                    return T.invSizeM.equals(n) ? 27 : 64; // size / stackLimit
                }
                if (rt == boolean.class) {
                    return Boolean.FALSE;      // canInteractWith 类残留防御（0227 无此法）
                }
            }
            if (pt.length == 1 && pt[0] == int.class) {
                if (rt == void.class) {        // setInventorySlotContents
                    stacks[((Integer) args[0]).intValue()] = args[1];
                    return null;
                }
                return stacks[((Integer) args[0]).intValue()]; // getStackInSlot
            }
            if (pt.length == 2 && pt[0] == int.class && pt[1] == int.class
                    && isClass.isAssignableFrom(rt)) {
                int i = ((Integer) args[0]).intValue();
                int c = ((Integer) args[1]).intValue();
                Object st = stacks[i];
                if (st == null) {
                    return null;
                }
                int cnt = isCountF.getInt(st);
                int id = isIdF.getInt(st);
                int dmg = isDmgF.getInt(st);
                if (cnt <= c) {
                    stacks[i] = null;
                    return st;
                }
                isCountF.setInt(st, Integer.valueOf(cnt - c));
                return newStack(id, c, dmg);
            }
            if (pt.length == 2 && pt[0] == int.class
                    && isClass.isAssignableFrom(pt[1]) && rt == void.class) {
                stacks[((Integer) args[0]).intValue()] = args[1];
                return null;
            }
            // Object 三法
            if ("equals".equals(n) && pt.length == 1 && pt[0] == Object.class) {
                return proxy == args[0];
            }
            if ("hashCode".equals(n) && pt.length == 0) {
                return Integer.valueOf(System.identityHashCode(proxy));
            }
            if ("toString".equals(n) && pt.length == 0) {
                return "MCAChest[" + name + "]";
            }
            throw new UnsupportedOperationException("IInventory face: " + n
                    + java.util.Arrays.toString(pt));
        }
    }

    // ---- 登记表 ----

    private static Map<String, Object> teMap(Object world, boolean create) {
        Map<String, Object> m = TE.get(world);
        if (m == null && create) {
            m = new HashMap<String, Object>();
            TE.put(world, m);
        }
        return m;
    }

    /** chest handle=Object[]{inv, stacksRef}。存在即取，缺则建。
     *  原生模式（chestClassG≠null，0320/0321/0325）=真容器实例（GUI 直接读写其 k[] 字段）；
     *  Proxy 模式（0227/0313/0316）=动态代理 27 槽。 */
    static Object[] chestHandle(Object world, int x, int y, int z) throws Exception {
        resolve(world);
        Map<String, Object> m = teMap(world, true);
        String k = key(x, y, z);
        Object h = m.get(k);
        if (h == null) {
            Object[] pair = new Object[2];
            if (chestClass != null) {
                Object inv = chestClass.getConstructor().newInstance();
                pair[1] = chestStacksF.get(inv);
                pair[0] = inv;
            } else {
                pair[1] = new Object[27];
                pair[0] = Proxy.newProxyInstance(iiClass.getClassLoader(),
                        new Class<?>[]{iiClass}, new ChestHandler("Chest", (Object[]) pair[1]));
            }
            m.put(k, pair);
            return pair;
        }
        return (Object[]) h;
    }

    /** 真 TileEntityFurnace。存在即取，缺则建。
     *  原生烧炼版（0325）：建后经 World.addTileEntity 登记——Chunk 腿置 world/xyz 字段
     *  并入 World.a 列表，World.b() 每 tick 调炉 d() 自烧（agent 不再 smelt，见 tick）。 */
    static Object furnaceHandle(Object world, int x, int y, int z) throws Exception {
        resolve(world);
        Map<String, Object> m = teMap(world, true);
        String k = key(x, y, z);
        Object te = m.get(k);
        if (te == null) {
            te = teFurnaceClass.getConstructor().newInstance();
            if (teAdd != null) {
                teAdd.invoke(world, Integer.valueOf(x), Integer.valueOf(y),
                        Integer.valueOf(z), te);
            }
            m.put(k, te);
        }
        return te;
    }

    /** 只读探测（getchest 不建）。返回 handle 或 null。 */
    static Object peek(Object world, int x, int y, int z) {
        Map<String, Object> m = teMap(world, false);
        return m == null ? null : m.get(key(x, y, z));
    }

    // ---- GUI 腿（REPLACE 注入体） ----

    /** CHEST_ACTIVATE 钩体：真 IInventory 供 GuiChest（双箱拼 InventoryLargeChest）。 */
    public static boolean onChestActivate(Object block, final Object world, int x, int y, int z,
                                          Object player) {
        try {
            resolve(world);
            // 邻箱搜索（原版 isThereANeighborChest 语义：±x 优先再 ±z）
            int nx = 0, nz = 0;
            boolean pair = false;
            if (blockId(world, x + 1, y, z) == T.idChest.intValue()) {
                nx = 1;
                pair = true;
            } else if (blockId(world, x - 1, y, z) == T.idChest.intValue()) {
                nx = -1;
                pair = true;
            } else if (blockId(world, x, y, z + 1) == T.idChest.intValue()) {
                nz = 1;
                pair = true;
            } else if (blockId(world, x, y, z - 1) == T.idChest.intValue()) {
                nz = -1;
                pair = true;
            }
            Object inv;
            if (pair) {
                Object[] h1 = chestHandle(world, x, y, z);
                Object[] h2 = chestHandle(world, x + nx, y, z + nz);
                // 小坐标=upper（原版同序）
                boolean selfFirst = (nx > 0) || (nx == 0 && nz > 0);
                Object u = selfFirst ? h1[0] : h2[0];
                Object l = selfFirst ? h2[0] : h1[0];
                inv = largeCtor.newInstance("Large chest", u, l);
            } else {
                inv = chestHandle(world, x, y, z)[0];
            }
            Method dm = dispChest;
            if (dm == null) {
                dm = player.getClass().getMethod(T.displayGuiChestM, iiClass);
                dispChest = dm;
            }
            dm.invoke(player, inv);
            MCAHooks.log("ERA_GUI OPENED chest " + x + "," + y + "," + z
                    + (pair ? " large (" + (x + nx) + "," + (z + nz) + ")" : ""));
            return true;
        } catch (Throwable t) {
            MCAHooks.log("ERA_GUI CHEST_FAIL " + x + "," + y + "," + z + " " + t);
            return false; // 不开 GUI=静默原版失败路径（原 NPE 已弃）
        }
    }

    /** FURNACE_ACTIVATE 钩体：真 TileEntityFurnace 供 GuiFurnace。 */
    public static boolean onFurnaceActivate(Object block, Object world, int x, int y, int z,
                                            Object player) {
        try {
            resolve(world);
            Object te = furnaceHandle(world, x, y, z);
            Method dm = dispFurnace;
            if (dm == null) {
                dm = player.getClass().getMethod(T.displayGuiFurnaceM, teFurnaceClass);
                dispFurnace = dm;
            }
            dm.invoke(player, te);
            MCAHooks.log("ERA_GUI OPENED furnace " + x + "," + y + "," + z);
            return true;
        } catch (Throwable t) {
            MCAHooks.log("ERA_GUI FURNACE_FAIL " + x + "," + y + "," + z + " " + t);
            return false;
        }
    }

    // ---- 熔炉 tick 腿（原版无 FurnaceRecipes/无 tick，agent 自实现，账本 §52） ----

    /** 烧炼配方（两版 id 全同，实 jar Block/Item 静态块实锤）。 */
    private static final Map<Integer, Integer> SMELT = new HashMap<Integer, Integer>();
    /** 燃料表：itemId→burnTime(tick)。 */
    private static final Map<Integer, Integer> FUEL = new HashMap<Integer, Integer>();
    static {
        SMELT.put(Integer.valueOf(12), Integer.valueOf(20));   // sand→glass
        SMELT.put(Integer.valueOf(4), Integer.valueOf(1));     // cobble→stone
        SMELT.put(Integer.valueOf(15), Integer.valueOf(265));  // oreIron→ingotIron
        SMELT.put(Integer.valueOf(14), Integer.valueOf(266));  // oreGold→ingotGold
        SMELT.put(Integer.valueOf(16), Integer.valueOf(263));  // oreCoal→coal
        SMELT.put(Integer.valueOf(319), Integer.valueOf(320)); // porkRaw→cooked
        SMELT.put(Integer.valueOf(17), Integer.valueOf(263));  // log→charcoal(coal)
        FUEL.put(Integer.valueOf(263), Integer.valueOf(1600)); // coal
        FUEL.put(Integer.valueOf(17), Integer.valueOf(600));   // log
        FUEL.put(Integer.valueOf(58), Integer.valueOf(300));   // workbench
    }

    /** onTick 腿：烧炼推进 + 已拆容器剪枝（方块 id 不再是 chest/furnace=弃登记）。 */
    public static void tick(Object world) {
        Map<String, Object> m = teMap(world, false);
        if (m == null || m.isEmpty()) {
            return;
        }
        List<String> drop = null;
        for (Map.Entry<String, Object> e : m.entrySet()) {
            String[] p = e.getKey().split(",");
            int x = Integer.parseInt(p[0]);
            int y = Integer.parseInt(p[1]);
            int z = Integer.parseInt(p[2]);
            try {
                Object h = e.getValue();
                if (h instanceof Object[]) { // chest
                    int id = blockId(world, x, y, z);
                    if (id != T.idChest.intValue()) {
                        if (drop == null) {
                            drop = new ArrayList<String>();
                        }
                        drop.add(e.getKey());
                        continue;
                    }
                } else { // furnace
                    int id = blockId(world, x, y, z);
                    if (id != T.idFurnace1.intValue() && id != T.idFurnace2.intValue()) {
                        if (drop == null) {
                            drop = new ArrayList<String>();
                        }
                        drop.add(e.getKey());
                        continue;
                    }
                    if (!Boolean.TRUE.equals(T.nativeSmelt)) {
                        smelt(h);
                    }
                }
            } catch (Throwable t) {
                MCAHooks.log("ERA_TE_TICK_ERROR " + e.getKey() + " " + t);
            }
        }
        if (drop != null) {
            for (String k : drop) {
                m.remove(k);
            }
        }
    }

    /** 单炉一 tick（标准熔炉语义：燃料续燃→cook 200 tick 出件）。 */
    private static void smelt(Object te) throws Exception {
        Object[] stacks = (Object[]) fStacks.get(te);
        int burn = fBurn.getInt(te);
        int cook = fCook.getInt(te);
        Object input = stacks[0];
        Object fuel = stacks[1];
        Integer out = input == null ? null : SMELT.get(Integer.valueOf(isIdF.getInt(input)));
        if (burn > 0) {
            burn--;
        }
        if (out == null) {
            cook = 0;
        } else {
            if (burn <= 0 && fuel != null) {
                Integer ft = FUEL.get(Integer.valueOf(isIdF.getInt(fuel)));
                if (ft != null) {
                    burn = ft.intValue();
                    fBurnTotal.setInt(te, burn);
                    stacks[1] = takeOne(fuel);
                }
            }
            if (burn > 0) {
                Object cur = stacks[2];
                boolean fits = cur == null
                        || (isIdF.getInt(cur) == out.intValue() && isCountF.getInt(cur) < 64);
                if (fits) {
                    cook++;
                    if (cook >= 200) {
                        cook = 0;
                        if (cur == null) {
                            stacks[2] = newStack(out.intValue(), 1, 0);
                        } else {
                            isCountF.setInt(cur, Integer.valueOf(isCountF.getInt(cur) + 1));
                        }
                        stacks[0] = takeOne(input);
                    }
                } else {
                    cook = 0;
                }
            } else {
                cook = 0;
            }
        }
        fBurn.setInt(te, burn);
        fCook.setInt(te, cook);
    }

    private static Object takeOne(Object st) throws Exception {
        int cnt = isCountF.getInt(st);
        if (cnt > 1) {
            isCountF.setInt(st, Integer.valueOf(cnt - 1));
            return st;
        }
        return null;
    }

    // ---- 捕获/读回 ----

    /** saveExport tiles 腿：JSON 数组串（无件=空串，调用方省键）。 */
    public static String exportTiles(Object world) throws Exception {
        Map<String, Object> m = teMap(world, false);
        if (m == null || m.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> e : m.entrySet()) {
            String[] p = e.getKey().split(",");
            if (sb.length() > 0) {
                sb.append(',');
            }
            Object h = e.getValue();
            sb.append("{\"x\":").append(p[0]).append(",\"y\":").append(p[1])
                    .append(",\"z\":").append(p[2]);
            if (h instanceof Object[]) {
                sb.append(",\"kind\":\"Chest\"");
                appendSlots(sb, (Object[]) ((Object[]) h)[1]);
            } else {
                sb.append(",\"kind\":\"Furnace\"");
                appendSlots(sb, (Object[]) fStacks.get(h));
                sb.append(",\"burn\":").append(fBurn.getInt(h))
                        .append(",\"burnTotal\":").append(fBurnTotal.getInt(h))
                        .append(",\"cook\":").append(fCook.getInt(h));
            }
            sb.append('}');
        }
        return sb.toString();
    }

    private static void appendSlots(StringBuilder sb, Object[] stacks) throws Exception {
        sb.append(",\"slots\":[");
        for (int i = 0; i < stacks.length; i++) {
            Object st = stacks[i];
            if (st == null) {
                continue;
            }
            if (sb.charAt(sb.length() - 1) != '[') {
                sb.append(',');
            }
            sb.append("{\"slot\":").append(i)
                    .append(",\"id\":").append(isIdF.getInt(st))
                    .append(",\"count\":").append(isCountF.getInt(st))
                    .append(",\"damage\":").append(isDmgF.getInt(st))
                    .append('}');
        }
        sb.append(']');
    }

    /**
     * saveimport 读回腿：chunk dat TileEntities（0415 形：id String + x/y/z Integer
     * + Items List<Compound{Slot Byte,id/Count/Damage}>，Furnace + BurnTime/CookTime
     * Short）重建登记。返回重建件数，形制不符件=计数跳过。
     */
    public static int readbackTiles(Object world, List<?> tiles) {
        int n = 0;
        try {
            resolve(world);
        } catch (Throwable t) {
            MCAHooks.log("ERA_TE_READBACK_RESOLVE_FAIL " + t);
            return 0;
        }
        for (Object o : tiles) {
            if (!(o instanceof Map)) {
                continue;
            }
            Map<?, ?> c = (Map<?, ?>) o;
            Object id = c.get("id");
            Object xo = c.get("x");
            Object yo = c.get("y");
            Object zo = c.get("z");
            if (!(id instanceof String) || !(xo instanceof Number)
                    || !(yo instanceof Number) || !(zo instanceof Number)) {
                continue;
            }
            int x = ((Number) xo).intValue();
            int y = ((Number) yo).intValue();
            int z = ((Number) zo).intValue();
            try {
                Object[] src = null;
                Object items = c.get("Items");
                if (items instanceof List) {
                    List<?> il = (List<?>) items;
                    int size = "Chest".equals(id) ? 27 : 3;
                    Object[] arr = new Object[size];
                    for (Object io : il) {
                        if (!(io instanceof Map)) {
                            continue;
                        }
                        Map<?, ?> ic = (Map<?, ?>) io;
                        Object slot = ic.get("Slot");
                        Object iid = ic.get("id");
                        if (!(slot instanceof Number) || !(iid instanceof Number)
                                || ((Number) iid).intValue() == 0) {
                            continue;
                        }
                        int si = ((Number) slot).intValue();
                        if (si < 0 || si >= size) {
                            continue;
                        }
                        Object cnt = ic.get("Count");
                        Object dmg = ic.get("Damage");
                        arr[si] = newStack(((Number) iid).intValue(),
                                cnt instanceof Number ? ((Number) cnt).intValue() : 1,
                                dmg instanceof Number ? ((Number) dmg).intValue() : 0);
                    }
                    src = arr;
                }
                if ("Chest".equals(id)) {
                    Object[] h = chestHandle(world, x, y, z);
                    Object[] dst = (Object[]) h[1];
                    if (src != null) {
                        System.arraycopy(src, 0, dst, 0,
                                Math.min(src.length, dst.length));
                    }
                    n++;
                } else if ("Furnace".equals(id)) {
                    Object te = furnaceHandle(world, x, y, z);
                    Object[] dst = (Object[]) fStacks.get(te);
                    if (src != null) {
                        System.arraycopy(src, 0, dst, 0,
                                Math.min(src.length, dst.length));
                    }
                    Object bt = c.get("BurnTime");
                    Object ct = c.get("CookTime");
                    if (bt instanceof Number) {
                        fBurn.setInt(te, ((Number) bt).intValue());
                    }
                    if (ct instanceof Number) {
                        fCook.setInt(te, ((Number) ct).intValue());
                    }
                    n++;
                }
            } catch (Throwable t) {
                MCAHooks.log("ERA_TE_READBACK_SKIP " + id + " " + x + "," + y + "," + z + " " + t);
            }
        }
        return n;
    }

    // ---- 容器 op 面（getchest/setchest/getfurnace 的 era 分支，账本 §52） ----

    private static Object[] stacksOf(Object h) throws Exception {
        return h instanceof Object[] ? (Object[]) ((Object[]) h)[1] : (Object[]) fStacks.get(h);
    }

    private static boolean isFurnaceBlock(int bid) {
        return bid == T.idFurnace1.intValue() || bid == T.idFurnace2.intValue();
    }

    private static void appendSlotText(StringBuilder b, Object[] stacks) throws Exception {
        for (int i = 0; i < stacks.length; i++) {
            Object s = stacks[i];
            if (s == null) {
                continue;
            }
            b.append(' ').append(i).append('=').append(isCountF.getInt(s))
                    .append('x').append(isIdF.getInt(s));
            int dmg = isDmgF.getInt(s);
            if (dmg != 0) {
                b.append(" d").append(dmg);
            }
        }
    }

    /** op=getchest era 面（同 0327 describeInv 文形）。容器块在位未开=空表建登记；非容器块=Rejected。 */
    public static String opGet(Object world, int x, int y, int z) throws Exception {
        resolve(world);
        Object h = peek(world, x, y, z);
        if (h == null) {
            int bid = blockId(world, x, y, z);
            if (bid == T.idChest.intValue()) {
                h = chestHandle(world, x, y, z);
            } else if (isFurnaceBlock(bid)) {
                h = furnaceHandle(world, x, y, z);
            } else {
                throw new WorldOps.Rejected("no-tileentity");
            }
        }
        Object[] stacks = stacksOf(h);
        StringBuilder b = new StringBuilder("slots=").append(stacks.length);
        appendSlotText(b, stacks);
        return b.toString();
    }

    /** op=setchest era 面（方块 id 选 chest/furnace；clear/id<=0=置空；非容器块=Rejected）。 */
    public static String opSet(Object world, int x, int y, int z, int slot,
            int id, int count, int damage, boolean clear) throws Exception {
        resolve(world);
        int bid = blockId(world, x, y, z);
        Object[] stacks;
        String kind;
        if (bid == T.idChest.intValue()) {
            stacks = (Object[]) chestHandle(world, x, y, z)[1];
            kind = "chest";
        } else if (isFurnaceBlock(bid)) {
            stacks = (Object[]) fStacks.get(furnaceHandle(world, x, y, z));
            kind = "furnace";
        } else {
            throw new WorldOps.Rejected("no-tileentity");
        }
        if (slot < 0 || slot >= stacks.length) {
            throw new WorldOps.Rejected("slot-out-of-range [0," + stacks.length + "): " + slot);
        }
        stacks[slot] = clear || id <= 0 ? null : newStack(id, count, damage);
        return "setchest " + x + "," + y + "," + z + " slot=" + slot + " "
                + (clear ? "cleared" : "<- " + id + " x" + count
                        + (damage == 0 ? "" : " dmg=" + damage)) + " (" + kind + ")";
    }

    /** op=getfurnace era 面（burn/cook/burning+3 槽，同 0327 文形）。 */
    public static String opFurnace(Object world, int x, int y, int z) throws Exception {
        resolve(world);
        Object h = peek(world, x, y, z);
        if (!(h != null && !(h instanceof Object[]))) {
            int bid = blockId(world, x, y, z);
            if (isFurnaceBlock(bid)) {
                h = furnaceHandle(world, x, y, z);
            } else if (h instanceof Object[]) {
                throw new WorldOps.Rejected("not-furnace");
            } else {
                throw new WorldOps.Rejected("no-tileentity");
            }
        }
        Object te = h;
        int b = fBurn.getInt(te);
        int c = fCook.getInt(te);
        StringBuilder sb = new StringBuilder("furnace burn=").append(b)
                .append(" cook=").append(c).append(" burning=").append(b > 0);
        appendSlotText(sb, (Object[]) fStacks.get(te));
        return sb.toString();
    }
}
