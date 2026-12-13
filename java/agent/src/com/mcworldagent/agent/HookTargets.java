package com.mcworldagent.agent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hook 指纹表（A2 起按版本分组：硬编码组以下，activate(versionId) 切换）。
 * inf-20100327/inf-20100618/inf-20100629/a1.1.2_01/a1.2.0/b1.2_02/b1.7.3/b1.7/
 * b1.7_01/b1.7.2/b1.8.1/b1.8/b1.8-pre2/b1.9-pre1/b1.9-pre2/b1.9-pre3-1350/
 * b1.9-pre3-1402/b1.9-pre5/b1.9-pre6/1.0.0-rc1/1.0.0-rc2-1633/1.0.0-rc2-1649/
 * 1.0.0-rc2-1656/b1.5_01/b1.4_01/b1.6/b1.6.1/b1.6.2/b1.6.3/b1.6.4/b1.6.5/b1.6.6/
 * a1.2.3/a1.2.3_01/a1.2.3_02/a1.2.3_04/a1.2.5/a1.1.0-1/a1.1.0-2/a1.1.2/
 * b1.8-pre1-1/b1.8-pre1-2 组=L-65 数据化退役（十二刀起硬编码钩组清零=GROUPS 零腿，
 * 钩组全谱 JSON fromTable 唯一路）
 * （运行时 JSON hooks 八件/四件/四件/五件/五件/五件/四件x4/四件x3/四件x10/
 * 四件x2/四件x7/五件x8/四件x2=旧
 * TARGETS_0327/TARGETS_0618/TARGETS_0629/TARGETS_1121/TARGETS_120/TARGETS_1202/
 * TARGETS_173/TARGETS_181/TARGETS_19pre2/TARGETS_19pre3/TARGETS_19pre1/
 * TARGETS_19pre5/TARGETS_19pre6/TARGETS_100rc1/TARGETS_100rc2/TARGETS_1501/
 * TARGETS_1401/TARGETS_16/TARGETS_123/TARGETS_125/TARGETS_110/TARGETS_18pre1 同形制，反射转写+
 * 逐字段等值校验在案，账本 §65/§66/§67/§68/§71/§72/§73/§74/§75/§76/§77/§78）；premain
 * 默认钩组=空组（resolver 必以已知 id 或 DEFAULT_ID 调 activate=JSON 组承接）。
 * 0327 原始 jar（SHA1 47b1b32430a211520993552ba0a5e00c1af44724）javap 全量扫描
 * 钉死的混淆实名。
 * 可读名对榫：姊妹仓 minecraft-verification-analysis 的
 * src-minecraft/src-minecraft-infdev-20100327 可读树（本地位置随环境；
 * World.java L93/L131、Minecraft.java L578、
 * ChunkProviderLoadOrGenerate.java L88、Chunk.java L276）。
 * 严格匹配纪律：类名 + 方法名 + 描述符 + access flags + 期望命中数，
 * 五项全中才织入；任一不符 = UNSUPPORTED 记录并跳过整类（绝不静默错钩）。
 */
public final class HookTargets {

    /** 注入方式。 */
    public static final int ENTRY = 1;            // 方法入口注入（对称压弹，帧形不变）
    public static final int ENTRY_AND_RESULT = 2; // 入口注入 + 返回值 DUP 观察
    /**
     * 受限构造器补全（戒律 §1"命令执行面零注入"的唯一豁免，spec spawn-explode-drop §6）：
     * 触发=指纹表 expectedHits:0（类在、<init> 被混淆管线剥掉的死代码实体类）；
     * 注入体=标准四指令构造器（ALOAD 0/ALOAD 1/INVOKESPECIAL super<init>/RETURN——
     * 构造器先 super 是 verifier 合法序列，非"构造期 this 作 INVOKESTATIC 实参"禁区）；
     * 父链缺构造→类校验 VerifyError→Class.forName 失败→spawn UNSUPPORTED=优雅降级。
     * 泛化背景=用户启示：0413/0414 版本全生物构造器丢失，本模式是跨版本复活能力非一次性补丁。
     */
    public static final int NEW_CTOR = 3;
    /**
     * RETURN 前注入（void 观察钩专用，hud-overlay 批）：同 ENTRY 对称压弹纪律；
     * 方法有多个 RETURN 时逐个注入=HUD 重复绘制同文本（幂等，视觉无差）。
     */
    public static final int EXIT = 4;
    /**
     * 方法体整体替换（L-48c GUI 劫持专用，账本 §24 v3 定稿兑现）：注入体
     * =ALOAD 0/ALOAD 1/INVOKESTATIC handler(Object,Object)V/RETURN，原方法体
     * 全弃（GuiNameLevel 死腿、k 门、FileDialog EDT 腿一并拆除）。
     * 戒律"命令执行面零注入"不适用=GUI 第四通道非 ops 命令面（§24 价值定位）；
     * 无分支无异常表=old verifier 合法；指纹五项全中纪律同 ENTRY 不变。
     */
    public static final int REPLACE = 5;
    /**
     * 方法体前缀无条件装载（GateFix 批，账本 §117④，仅 WORLD_GATE_BYPASS）：
     * 注入体=ALOAD_0/ALOAD_1/PUTFIELD(gateField) 零回调零分支——setLevel 闸失败路
     * 原生不装 theWorld（javap 实锤 putfield 仅闸成功支），本腿先无条件装
     * theWorld=实参，原方法体其余腿（通知/保存触发等）保留照跑。
     * 直线指令无异常表=old verifier 合法；与同法 LOAD_WORLD 共存由
     * Transformers.visitMethod 链式包裹承接。
     */
    public static final int PREFIX_INSTALL = 6;

    /** 钩 id（注入 dispatch 用）。 */
    public static final String WORLD_CTOR = "world-ctor";
    public static final String SAVE_WORLD = "save-world";
    public static final String LOAD_WORLD = "load-world";
    public static final String RUN_TICK = "run-tick";
    public static final String LOAD_CHUNK = "load-chunk";
    public static final String GEN_HEIGHT = "gen-height";
    public static final String GIANT_CTOR = "giant-ctor";
    // [L-48k] 0227/0313 六叶构造器补钉（账本 §50，用户判决③随本批）：
    // NEW_CTOR 复活面泛化到 mob 叶类——两件 javap 实锤叶 <init>(World) 被混淆管线
    // 剥除（0327 resurrect 配方同型），superOwner=父链（pig/sheep→Animal a.c.b.a，
    // spider/skeleton/creeper/zombie/giant→Monster a.c.a.e）。spawn 值腿仍待
    // 工程二接通（§25 三重死面），本批=机制+键位就位。
    public static final String PIG_CTOR = "pig-ctor";
    public static final String SHEEP_CTOR = "sheep-ctor";
    public static final String SPIDER_CTOR = "spider-ctor";
    public static final String SKELETON_CTOR = "skeleton-ctor";
    public static final String CREEPER_CTOR = "creeper-ctor";
    public static final String ZOMBIE_CTOR = "zombie-ctor";
    public static final String HUD_RENDER = "hud-render";
    // [L-38 0321 Session Conflict 屏蔽模块] 心跳 worker ENTRY：注入体把租约 E 拨回
    // ticksRan（本地续租），6000 tick 双闸门永不越线=冲突屏/停心跳/渲染停摆全灭活。
    // 窗口=0321 单版（0320 无、0325 已拆，姊妹仓串面扫描），详见案卷 §31。
    public static final String SESSION_PING = "session-ping";
    // [L-48c GUI 劫持腿（账本 §24 v3 兑现，era 六件专属=0327 起整套删除）]
    // GUI_SCREEN=GuiLoadLevel.updateScreen ENTRY（首帧喂五槽假数据+隐 button[5]）；
    // GUI_ACTION=GuiLoadLevel.actionPerformed REPLACE（槽点击分接 save/load，
    // c.p GuiNameLevel 死腿随原方法体一并弃）。
    public static final String GUI_SCREEN = "gui-screen";
    public static final String GUI_ACTION = "gui-action";
    // [E1 工程一容器 GUI 腿（账本 §52）] 0227/0313 BlockChest/BlockFurnace
    // .blockActivated(World,III,EntityPlayer)Z REPLACE——原版传 null TE 进
    // GuiChest/GuiFurnace 构造期解引用即 NPE（姊妹仓容器案 §1/§2）。改道 agent
    // handler ReimplContainers.onActivate 供真 IInventory（chest=Proxy 27 槽、
    // 双箱拼 InventoryLargeChest；furnace=直构 TileEntityFurnace）再 displayGUI*。
    public static final String CHEST_ACTIVATE = "chest-activate";
    public static final String FURNACE_ACTIVATE = "furnace-activate";
    // [E1/E2 §52 修复批] era tick 挪进 World.d()V ENTRY：原版调用点被 runTick 的
    // 暂停标志 l 门控（实 jar 字节码实锤）——挂 RUN_TICK 入口=暂停时不停 tick（用户活报）。
    public static final String ERA_WORLD_TICK = "era-world-tick";
    // [§52 修复批三腿] 实 jar renderEntities=恒 return 死桩（offset 0-20 双检早退，
    // 活体 E:0/0+F5 不可见实锤）——REPLACE 改道 agent 绘制循环（RenderManager.a(Entity,F)）。
    public static final String RENDER_ENTITIES = "render-entities";
    // [§52 放置腿] infdev 放置实体碰撞判定被整删（0313/0316 树对比实锤：World 无
    // checkIfAABBIsClear、调用点孤儿 AABB 残骸、preventEntitySpawning 字段删）——
    // REPLACE ItemBlock.onItemUse：原体复刻+0223 形网格占用门（player 已入格）。
    public static final String ITEM_PLACE = "item-place";
    // [§52 修复批三·掉落腿] Block.dropBlockAsItem 原体=孤儿 EntityItem 从不入世界
    // （0313 树 Block L262 构造即弃，era 无 spawnEntityInWorld 腿=破坏无掉落根因；
    // EntityPlayer.dropPlayerItem 同病）——REPLACE 复刻原体型制+入双轨。
    // 调用点 PlayerControllerSP.sendBlockRemoved 先删块后掉落=出生点空腔，物理自落贴地。
    public static final String BLOCK_DROP = "block-drop";
    // [§52 修复批三·拾取腿] 0313 全树无拾取机制（delayBeforeCanPickup 仅自减一处消费）
    // ——EXIT 注入 EntityItem.a_()（onUpdate）本体：物品自己的 tick 尾做玩家盒碰撞+入包
    // （=0327+/beta 原生拾取腿形制，非 agent 体外扫描；用户判决②：恢复功能须长回 MC 自身）。
    public static final String ERA_ITEM_PICKUP = "era-item-pickup";
    // [§52 修复批三·Q 丢弃腿] EntityPlayer.dropPlayerItemWithRandomChoice 同病孤儿件
    // （0313 树 L116-129：构造 EntityItem+抛掷动量后置之，从不入世界；Q 键
    // Minecraft L710 与 GuiContainer 丢弃全汇于此 final 法=单点 REPLACE 全覆盖）。
    public static final String PLAYER_DROP = "player-drop";
    // [§52 修复批四·箭孤儿腿] EntityArrow(World,EntityLiving) 构造 EXIT→onArrowBorn——
    // 0227/0313 骷髅 attackEntity 与 ItemBow 松弓均 new EntityArrow 后从不入世界
    // （era 承重柱摘除，PLAYER_DROP 同病）；构造单点=两射手全覆盖。
    public static final String ERA_ARROW_ADD = "era-arrow-add";
    // [§52 修复批四·0316 苦力怕腿] 0316 EntityCreeper.attackEntity 起爆=只
    // setEntityDead（createExplosion 0320 才有，树 L40-49 实锤=孤儿爆腿同 era 病）——
    // EXIT 注入 onCreeperBoom 收死件，World.a()V tick 外排空走 0320 移植爆炸。
    public static final String ERA_CREEPER_BOOM = "era-creeper-boom";
    // [Indev 战役批1（账本 §108）] GEN_SEED=LevelGenerator.generate(String,III)World
    // ENTRY_AND_RESULT：0223 树证 ctor 不消费 rand、generate 三 int=尺寸非种子、
    // rand=new Random() 系统种子——ENTRY 读 Random 内 AtomicLong 捕原始种子，
    // ARETURN 绑 (seed,world) 对供 seedInfo/getinfo（批2 活体门保留）。
    public static final String GEN_SEED = "gen-seed";
    // [GateFix 批（账本 §117④⑤）] Minecraft.setLevel theWorld 闸旁路腿：Indev/Infdev
    // 24 件 setLevel 闸=minecraft.net 握手校验（javap 实锤 putfield d 仅闸成功支）
    // →离线进界 theWorld 不装，存盘/换界/载盘全死。本钩 PREFIX_INSTALL 无条件先装
    // theWorld=实参（闸的其余腿保留）。表范围 24 件+0125/0321 剔除判决=VERDICT.md。
    public static final String WORLD_GATE_BYPASS = "world-gate-bypass";

    public static final class Target {
        public final String className;  // internal name
        public final String methodName;
        public final String desc;
        public final int access;        // 期望精确 access flags
        public final int expectedHits;  // (name,desc) 期望命中数
        public final int injectMode;
        public final String hookId;
        public final String label;
        public final String superOwner; // 仅 NEW_CTOR：INVOKESPECIAL 目标父类 internal name
        // [L-66 实现批，账本 §92] 仅 NEW_CTOR：super 后常量初始化段（4 元组
        // owner|name|desc|const 逐条，0415 原生叶构造器逐指令转写 oracle）；null=super-only。
        public final String[][] ctorFields;
        // [GateFix 批] 仅 PREFIX_INSTALL：Minecraft theWorld 字段名（=VersionTable.mcWorldF，
        // PUTFIELD 目标）；其余模式=null。
        public final String gateField;

        Target(String className, String methodName, String desc, int access,
               int expectedHits, int injectMode, String hookId, String label) {
            this(className, methodName, desc, access, expectedHits, injectMode, hookId, label, null, null);
        }

        Target(String className, String methodName, String desc, int access,
               int expectedHits, int injectMode, String hookId, String label, String superOwner) {
            this(className, methodName, desc, access, expectedHits, injectMode, hookId, label,
                    superOwner, null);
        }

        Target(String className, String methodName, String desc, int access,
               int expectedHits, int injectMode, String hookId, String label,
               String superOwner, String[][] ctorFields) {
            this(className, methodName, desc, access, expectedHits, injectMode, hookId, label,
                    superOwner, ctorFields, null);
        }

        Target(String className, String methodName, String desc, int access,
               int expectedHits, int injectMode, String hookId, String label,
               String superOwner, String[][] ctorFields, String gateField) {
            this.className = className;
            this.methodName = methodName;
            this.desc = desc;
            this.access = access;
            this.expectedHits = expectedHits;
            this.injectMode = injectMode;
            this.hookId = hookId;
            this.label = label;
            this.superOwner = superOwner;
            this.ctorFields = ctorFields;
            this.gateField = gateField;
        }
    }

    /**
     * [L-65 六刀，账本 §72] b1.7.3 钩组 TARGETS_173（四钩）硬编码退役=运行时
     * JSON b1.7.3.json hooks 四件承接（b1.7/b1.7_01/b1.7.2 同形制派生件各载）；
     * 详表 verscan/b1.7.3.md §9 取证原文见 JSON provenance。
     */

    /**
     * [L-65 七刀，账本 §73] b1.8.1 钩组 TARGETS_181（四钩）硬编码退役=运行时
     * JSON b1.8.1.json hooks 四件承接（b1.8/b1.8-pre2 同形制派生件各载）；
     * 详表 verscan/b1.8.1.md §1 取证原文见 JSON provenance。
     */

    /**
     * [L-65 十二刀，账本 §78] b1.8-pre1-1/-2 钩组 TARGETS_18pre1（四钩）硬编码
     * 退役=运行时 JSON b1.8-pre1-1.json/b1.8-pre1-2.json hooks 四元组承接
     * （groupFor fromTable 路，八字段等值校验 0 diff 在案；独立映射带 ru/nx/abi
     * 严禁复用 181 组判决+SAVE_WORLD=ru.a(Lnx;)V ENTRY/LOAD_WORLD 三参 EXIT
     * 判决 B 超集/RUN_TICK=k()V/HUD_RENDER=abi.a(FZII)V EXIT（fv.D 门 vs 181
     * fv.E 断代）原文=各件 provenance+老 mca-anchor 锚件，git 史）。
     */

    /**
     * [L-65 十一刀，账本 §77] Alpha 系三钩组 TARGETS_123（a1.2.3 系四件共用五元组）/
     * TARGETS_125（pt/nk 两 delta 独立组）/TARGETS_110（a1.1.0 两件 nt 断代组）
     * 硬编码退役=运行时 JSON a1.2.3/a1.2.3_01/a1.2.3_02/a1.2.3_04/a1.2.5/
     * a1.1.0-1/a1.1.0-2/a1.1.2 八件 hooks 五元组承接（groupFor fromTable 路，
     * 六元组全等校验 0 diff 在案；a1.1.2 组=表 hookSpecs 同值入件，四刀先例；
     * 断代判决原文=各件 provenance+详表 a1.2.3 系与 a1.1.0 系草稿锚旧档案件，git 史）。
     */

    /**
     * [L-65 九刀，账本 §75] b1.5_01/b1.4_01 钩组 TARGETS_1501/TARGETS_1401
     * （各四钩）硬编码退役=运行时 JSON b1.5_01.json/b1.4_01.json hooks 四件
     * 承接（groupFor fromTable 路，六元组全等校验 0 diff 在案；断代判决原文
     * 见各件 provenance+详表 verscan/b1.5_01.md、b1.4_01.md §钩面段）。
     */

    /**
     * [L-65 十刀，账本 §76] b1.6 钩组 TARGETS_16（四钩）硬编码退役=运行时
     * JSON b1.6.json+b1.6.{1..6}.json hooks 四件×七件承接（groupFor fromTable
     * 路，八字段等值校验 0 diff 在案；断代/复用判决原文见各件 provenance+
     * 详表 verscan/b1.6 草稿锚旧档案件，git 史）。
     */

    private static final Map<String, Target[]> GROUPS = new HashMap<String, Target[]>();

    static {
        // [L-65 六刀，账本 §72] b1.7.3 组硬编码退役=JSON hooks 四件承接（groupFor fromTable 路）。
        // [L-65 七刀，账本 §73] b1.8.1 组硬编码退役=JSON hooks 四件承接（同路）。
        // [L-65 八刀，账本 §74] b1.9-pre 六组+RC 四组=TARGETS_19pre2/19pre3/
        // 19pre1/19pre5/19pre6/100rc1/100rc2 七数组+GROUPS×10 硬编码退役
        // =各件 JSON hooks 四件承接（同路；1350/1649/1656 派生件自载全谱）。
        // [L-65 九刀，账本 §75] b1.5_01/b1.4_01 组硬编码退役=各件 JSON hooks
        // 四件承接（groupFor fromTable 路）。
        // [L-65 十刀，账本 §76] b1.6 带七版组硬编码退役=各件 JSON hooks
        // 四件承接（groupFor fromTable 路；钩四项 class/method/desc/access
        // 六版全等判决见各件 provenance）。
        // [L-65 六刀，账本 §72] 全覆盖批产 b1.7 带批（L-13）三版组随 TARGETS_173
        // 退役=各件 JSON hooks 承接（六元组全等判决见各件 provenance）。
        // [L-65 七刀，账本 §73] 全覆盖批产 b1.8 带批（L-14）b1.8/b1.8-pre2 两版组
        // 随 TARGETS_181 退役=各件 JSON hooks 承接（六元组全等判决见各件 provenance）。
        // pre1 两件=独立映射带未入组。
        // [L-65 十二刀，账本 §78] b1.8-pre1 取证批（L-16）两件组（ru/nx/abi 三字母
        // 断代 vs 181，禁复用判决；同数组双登记=单映射两构建）硬编码退役
        // =各件 JSON hooks 四元组承接（groupFor fromTable 路）。**本刀起 GROUPS 零腿
        // =钩组全谱 JSON 唯一路**。
        // [L-65 十一刀，账本 §77] Alpha 系七腿（a1.2.3/_01/_02/_04+a1.2.5+
        // a1.1.0-1/-2）硬编码退役=各件 JSON hooks 五元组承接（groupFor fromTable
        // 路；a1.1.2 本无腿=表 hookSpecs 路同值入件，四刀先例）。
    }

    private static volatile Map<String, List<Target>> BY_CLASS = index(new Target[0]);

    private static Map<String, List<Target>> index(Target[] group) {
        Map<String, List<Target>> m = new HashMap<String, List<Target>>();
        for (Target t : group) {
            List<Target> list = m.get(t.className);
            if (list == null) {
                list = new ArrayList<Target>();
                m.put(t.className, list);
            }
            list.add(t);
        }
        return m;
    }

    /** premain 期版本激活（B5：GROUPS 未收录且激活表带 JSON hookSpecs=数据驱动组；
     *  L-65：0327 组亦入 JSON 路——未知 id/无钩组=空组+HOOK-ACTIVATE-MISS 响亮，
     *  旧「未知回退 0327 组」由五项指纹全中门保证实质等价=错版绝不错钩）。 */
    public static synchronized void activate(String versionId) {
        Target[] group = groupFor(versionId);
        if (group == null) {
            MCWorldAgent.logTransform("HOOK-ACTIVATE-MISS " + versionId + " -> empty group");
            group = new Target[0];
        }
        BY_CLASS = index(group);
    }

    /** 版本钩组解析（激活路径与离线调试工具共用）：硬编码 GROUPS 优先，
     *  未收录=运行时表 JSON hookSpecs（无表/无钩/校验违例=null）。 */
    static Target[] groupFor(String versionId) {
        Target[] group = GROUPS.get(versionId);
        return group != null ? group : fromTable(VersionRegistry.byVersionId(versionId));
    }

    /** JSON hookSpecs→钩组（class|name|desc|access|hits|mode 六元组逐条解析，
     *  key 升序=确定性）。GIANT_CTOR 例外七元组（末位 superOwner，NEW_CTOR
     *  补构造器=0327 resurrect 配方运行时化，0413/0414 复缺窗口件）；
     *  [L-66 实现批，账本 §92] CTOR 白名单键再容 7+4k 元组（七元组尾追加
     *  k 条 owner|name|desc|const 常量段=0415 原生叶构造器 putfield 面，
     *  super-only 旧形 k=0 零变化）；其余 NEW_CTOR 违例=响亮跳过整组返回
     *  null（调用方=空组+响亮日志，L-65 起）。 */
    static Target[] fromTable(VersionTable t) {
        if (t == null || t.hookSpecs.isEmpty()) {
            return null;
        }
        String[] keys = t.hookSpecs.keySet().toArray(new String[0]);
        java.util.Arrays.sort(keys);
        List<Target> out = new ArrayList<Target>();
        for (int i = 0; i < keys.length; i++) {
            String key = keys[i];
            String spec = t.hookSpecs.get(key);
            String[] p = spec.split("\\|", -1);
            String hookId = hookIdOf(key);
            int mode;
            int access;
            int hits;
            String superOwner = null;
            String[][] ctorFields = null;
            try {
                boolean ctorKey = isSevenCtorKey(key);
                if (hookId == null || (p.length != 6
                        && !(ctorKey && p.length >= 7 && (p.length - 7) % 4 == 0))) {
                    throw new IllegalArgumentException("bad key/arity");
                }
                mode = modeOf(p[5]);
                if (mode < 0 || (mode == NEW_CTOR && !(ctorKey && p.length >= 7
                        && (p.length - 7) % 4 == 0))
                        || (mode == REPLACE && !isReplaceKey(key))) {
                    throw new IllegalArgumentException("mode '" + p[5] + "' unsupported from JSON");
                }
                // [GateFix 批] PREFIX_INSTALL 双向专键门：mode 只许 WORLD_GATE_BYPASS 用，
                // 该键也只许此 mode；mcWorldF 槽必钉+desc 单引用参 void（ALOAD_1=World 实参、
                // PUTFIELD 型=desc 内 Lxxx 的形制前提）。违例=响亮跳过整组（L-65 起纪律）。
                if (mode == PREFIX_INSTALL || WORLD_GATE_BYPASS.equals(hookId)) {
                    if (mode != PREFIX_INSTALL || !"WORLD_GATE_BYPASS".equals(key)) {
                        throw new IllegalArgumentException("PREFIX_INSTALL<->WORLD_GATE_BYPASS pairing");
                    }
                    if (t.mcWorldF == null || t.mcWorldF.length() == 0) {
                        throw new IllegalArgumentException("mcWorldF slot not pinned");
                    }
                    if (!isSingleRefVoid(p[2])) {
                        throw new IllegalArgumentException("gate desc not (Lcls;)V: " + p[2]);
                    }
                }
                if (p.length >= 7) {
                    superOwner = p[6];
                }
                if (p.length > 7) {
                    ctorFields = parseCtorFields(key, p);
                }
                access = Integer.parseInt(p[3]);
                hits = Integer.parseInt(p[4]);
            } catch (RuntimeException bad) {
                MCWorldAgent.logTransform("HOOK-JSON-SKIP " + t.versionId + " " + key
                        + " " + bad + " -> fallback group");
                return null;
            }
            out.add(new Target(p[0], p[1], p[2], access, hits, mode, hookId,
                    "json:" + t.versionId + ":" + key, superOwner, ctorFields,
                    mode == PREFIX_INSTALL ? t.mcWorldF : null));
        }
        return out.toArray(new Target[0]);
    }

    /** 单引用参 void 描述符判定 `(Lxxx;)V`（WORLD_GATE_BYPASS 形制校验腿）。 */
    static boolean isSingleRefVoid(String desc) {
        return desc.length() > 4 && desc.startsWith("(L") && desc.endsWith(";)V")
                && desc.indexOf(';') == desc.length() - 3;
    }

    /** NEW_CTOR 尾段配方解析（七元组后每 4 段=owner|name|desc|const，账本 §92）：
     *  desc 白名单=Ljava/lang/String;/F/I/Z，const 按 desc 可解析校验；
     *  发射面=Transformers NEW_CTOR 段（ALOAD0/LDC/PUTFIELD 逐条）。违例抛。 */
    static String[][] parseCtorFields(String key, String[] p) {
        int n = (p.length - 7) / 4;
        String[][] fields = new String[n][4];
        for (int i = 0; i < n; i++) {
            String owner = p[7 + i * 4];
            String name = p[8 + i * 4];
            String desc = p[9 + i * 4];
            String cv = p[10 + i * 4];
            if (owner.length() == 0 || name.length() == 0) {
                throw new IllegalArgumentException(key + " ctor field " + i + " empty owner/name");
            }
            if ("Ljava/lang/String;".equals(desc)) {
                // 常量=任意串（texture 路径等，MiniJson 已剥 JSON 转义）
            } else if ("F".equals(desc)) {
                Float.parseFloat(cv);
            } else if ("I".equals(desc)) {
                Integer.parseInt(cv);
            } else if ("Z".equals(desc)) {
                if (!"0".equals(cv) && !"1".equals(cv)) {
                    throw new IllegalArgumentException(key + " ctor field " + i + " bool wants 0/1");
                }
            } else {
                throw new IllegalArgumentException(key + " ctor field " + i
                        + " desc '" + desc + "' unsupported");
            }
            fields[i] = new String[] { owner, name, desc, cv };
        }
        return fields;
    }

    /** 七元组白名单（NEW_CTOR 补构造器面，[L-66] 起兼 7+4k 配方段载体）：
     *  GIANT_CTOR 原件 + [L-48k] 六叶（0227/0313 mob 叶类构造器复缺窗口，账本 §50）。 */
    static boolean isSevenCtorKey(String key) {
        return "GIANT_CTOR".equals(key) || "PIG_CTOR".equals(key)
                || "SHEEP_CTOR".equals(key) || "SPIDER_CTOR".equals(key)
                || "SKELETON_CTOR".equals(key) || "CREEPER_CTOR".equals(key)
                || "ZOMBIE_CTOR".equals(key);
    }

    /** REPLACE 白名单（注入器按 hookId 分派发射形，Transformers.ReplaceMV）：
     *  GUI_ACTION 旧形（void，this+1 参）+ [E1] CHEST/FURNACE_ACTIVATE
     *  （boolean 返回，5 参透传）。 */
    static boolean isReplaceKey(String key) {
        return "GUI_ACTION".equals(key) || "CHEST_ACTIVATE".equals(key)
                || "FURNACE_ACTIVATE".equals(key) || "RENDER_ENTITIES".equals(key)
                || "ITEM_PLACE".equals(key) || "BLOCK_DROP".equals(key)
                || "PLAYER_DROP".equals(key);
    }

    /** 钩名 key→hookId 常量白名单（与注入 dispatch 面同名，零特判版本）。 */
    static String hookIdOf(String key) {
        if ("SAVE_WORLD".equals(key)) return SAVE_WORLD;
        if ("WORLD_CTOR".equals(key)) return WORLD_CTOR;
        if ("LOAD_WORLD".equals(key)) return LOAD_WORLD;
        if ("RUN_TICK".equals(key)) return RUN_TICK;
        if ("LOAD_CHUNK".equals(key)) return LOAD_CHUNK;
        if ("GEN_HEIGHT".equals(key)) return GEN_HEIGHT;
        if ("GIANT_CTOR".equals(key)) return GIANT_CTOR;
        if ("PIG_CTOR".equals(key)) return PIG_CTOR;
        if ("SHEEP_CTOR".equals(key)) return SHEEP_CTOR;
        if ("SPIDER_CTOR".equals(key)) return SPIDER_CTOR;
        if ("SKELETON_CTOR".equals(key)) return SKELETON_CTOR;
        if ("CREEPER_CTOR".equals(key)) return CREEPER_CTOR;
        if ("ZOMBIE_CTOR".equals(key)) return ZOMBIE_CTOR;
        if ("HUD_RENDER".equals(key)) return HUD_RENDER;
        if ("SESSION_PING".equals(key)) return SESSION_PING;
        if ("GUI_SCREEN".equals(key)) return GUI_SCREEN;
        if ("GUI_ACTION".equals(key)) return GUI_ACTION;
        if ("CHEST_ACTIVATE".equals(key)) return CHEST_ACTIVATE;
        if ("FURNACE_ACTIVATE".equals(key)) return FURNACE_ACTIVATE;
        if ("ERA_WORLD_TICK".equals(key)) return ERA_WORLD_TICK;
        if ("RENDER_ENTITIES".equals(key)) return RENDER_ENTITIES;
        if ("ITEM_PLACE".equals(key)) return ITEM_PLACE;
        if ("BLOCK_DROP".equals(key)) return BLOCK_DROP;
        if ("ERA_ITEM_PICKUP".equals(key)) return ERA_ITEM_PICKUP;
        if ("PLAYER_DROP".equals(key)) return PLAYER_DROP;
        if ("ERA_ARROW_ADD".equals(key)) return ERA_ARROW_ADD;
        if ("ERA_CREEPER_BOOM".equals(key)) return ERA_CREEPER_BOOM;
        if ("GEN_SEED".equals(key)) return GEN_SEED;
        if ("WORLD_GATE_BYPASS".equals(key)) return WORLD_GATE_BYPASS;
        return null;
    }

    static boolean isKnownHookKey(String key) {
        return hookIdOf(key) != null;
    }

    /** 注入位名→常量；未知=-1（装载校验拒收）。 */
    static int modeOf(String mode) {
        if ("ENTRY".equals(mode)) return ENTRY;
        if ("ENTRY_AND_RESULT".equals(mode)) return ENTRY_AND_RESULT;
        if ("NEW_CTOR".equals(mode)) return NEW_CTOR;
        if ("EXIT".equals(mode)) return EXIT;
        if ("REPLACE".equals(mode)) return REPLACE;
        if ("PREFIX_INSTALL".equals(mode)) return PREFIX_INSTALL;
        return -1;
    }

    public static Target[] forClass(String internalName) {
        List<Target> list = BY_CLASS.get(internalName);
        return list == null ? new Target[0] : list.toArray(new Target[0]);
    }

    /** [L-48k] 当前激活钩组是否含该 hookId（WorldOps spawn 手置门控用——
     *  硬编码组与 JSON hookSpecs 组统一覆盖，账本 §50）。 */
    public static boolean hasHookId(String hookId) {
        for (List<Target> l : BY_CLASS.values()) {
            for (int i = 0; i < l.size(); i++) {
                if (l.get(i).hookId.equals(hookId)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 测试缝（先例=CommandChannel.LISTOPS 包内可见）：直灌钩组绕 GROUPS/JSON，
     *  仅无头织入冒烟用；生产路径零调用。 */
    static void activateForTest(Target[] group) {
        BY_CLASS = index(group);
    }

    private HookTargets() {
    }
}
