package com.mcworldagent.agent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 版本登记表（A1 迁移批 + A2 双表）。inf-20100327/inf-20100618/inf-20100629/a1.1.2_01/a1.2.0/b1.2_02/b1.7.3/b1.7/b1.7_01/b1.7.2/b1.8.1/b1.8/b1.8-pre2/b1.9-pre1/b1.9-pre2/b1.9-pre3-1350/b1.9-pre3-1402/b1.9-pre5/b1.9-pre6/1.0.0-rc1/1.0.0-rc2-1633/1.0.0-rc2-1649/1.0.0-rc2-1656=L-65 数据化批退役硬编码
 * （运行时 JSON=java/agent/registry/fingerprints/inf-20100327.json 全谱 70 ops+10 mobs+8 hooks、
 * inf-20100618.json 34 ops+4 hooks、inf-20100629.json 42 ops+10 mobs+4 hooks、
 * a1.1.2_01.json 47 ops+9 mobs+5 hooks、a1.2.0.json 50 ops+9 mobs+5 hooks、
 * b1.2_02.json 49 ops+9 mobs+5 hooks、
 * b1.7.3.json 70 ops+9 mobs+4 hooks（b1.7/b1.7_01/b1.7.2=同形制派生件，
 * 仅 versionId/jarSha1 两键差异=derive17 零断代案的 JSON 化）、
 * b1.8.1.json 96 ops+8 mobs+4 hooks（b1.8/b1.8-pre2=同形制派生件，
 * 仅 versionId/jarSha1 两键差异=derive18 零断代案的 JSON 化）、
 * b1.9-pre1/pre2/pre3-1350/pre3-1402/pre5/pre6+1.0.0-rc1/rc2-1633/rc2-1649/
 * rc2-1656 十件=八刀退役（账本 §74，build19pre 五法+build100rc 两法+derive 三法
 * +HookTargets 七钩组+GROUPS 十腿全转 JSON 承接）
 * （覆盖旧 mca-anchor 锚件，原件存 git 史），
 * 转写=反射 dump 不手抄，删码前逐字段等值校验 0 diff 在案，账本 §65/§66/§67/§68/§71/§72/§73/§74；
 * 三档建模见 spec .trae/specs/version-registry-a2/spec.md）。
 * A2 激活模型：premain 期 VersionResolver 选表 → activate(versionId)；
 * WorldOps 类初始化在其后，static final 表值别名即取激活表（现网时序天然保证；
 * 0327 默认表 L-65 起由运行时 JSON 件承接，缺失=VERSION-DEFAULT-MISS 响亮）。
 * 取证出处速查（全量证据在案卷，此处只留指针）：
 *   World 写读/时间/出生点  = docs/architecture/agent-command-channel + phase1-first-brick
 *   tp/实体定位             = tp 批 javap 全量反汇编 303 类
 *   物品栏 give/inv         = give 批案卷
 *   spawn/explode/drop      = spawn-explode-drop 批（源码树+javap 双路）
 *   grow/clear              = .trae/specs/grow-clear/spec.md（骨粉=官方强熟判决）
 *   invulnerable            = sed-1 批（attackEntityFrom 单入口实锤）
 *   tileentity              = tileentity-batch 案卷
 *   meta/getlight/genscatter = meta 轮（含翻案记录）
 * 后续批：A2=0618 表接入（含方法缺失/签名差异/语义差异三档建模）；
 * B5/F6=JSON 装载替换本硬编码工厂（锚库见 java/agent/registry/fingerprints/；
 * B5 已落地=JSON 并存装载见 static 块尾注，硬编码优先，8 表行为零变化）。
 */
public final class VersionRegistry {

    private VersionRegistry() {
    }

    private static final VersionTable T_1501 = build1501();
    private static final VersionTable T_1401 = build1401();
    private static final VersionTable T_16 = build16();
    // 全覆盖批产试点转正批（2026-11-28，L-12）：b1.6 家族六版=SlotVerify v1 自动
    // 继承校验草稿锚（registry/fingerprints/b1.6.{1..6}.json）转写转正。
    // 1.6.1-1.6.4=零断代（69/69 槽全绿，与 build16 全同形）；
    // 1.6.5/1.6.6=断代（si aD 起整段右移一位+lo int 组右移一位；断代起点=b1.6.5）：
    // healthF X→Y / yawF aR→aS / pitchF aS→aT / pos aL-aN→**aM-aO** / mot
    // aO-aQ→**aP-aR**（pos/mot 位移=b1.6.5 活体翻案腿 2026-11-28——SlotVerify
    // 原判「double 组不动」系字母存在性假绿，活体 getplayer 循环错位实锤后
    // javap 三版对拍钉死；工具已补 pos DLOAD 语义腿+mot 布局腿）。语义锚=字节码
    // 证据（LDC "Health"→GETFIELD I；(DDDFF)V 全体方法 DLOAD 1/3/5→PUTFIELD D、
    // FLOAD 7/8→PUTFIELD F），log=%TEMP%\mcaut\exp\fullcov\b1.6.*.log。
    // 单源=derive16 继承 build16()（76 槽+9 mob+mobs 全量），
    // 对榫=A2Table16FamilyTest 六版逐槽 vs 草稿 JSON+BY_SHA1 反查+TARGETS_16
    // 复用（钩四项 class/method/desc/access 六版全等，SlotVerify 已验）。
    private static final VersionTable T_161 = derive16("b1.6.1", "63a66d6d145696296bdaaeaba0a42f738b87a362", "X", "aR", "aS", false);
    private static final VersionTable T_162 = derive16("b1.6.2", "e8aa50949b077b672be2e651ea3f7b1bbd9020e1", "X", "aR", "aS", false);
    private static final VersionTable T_163 = derive16("b1.6.3", "924e36dbb7c64abb30a95fe35f5affb5176f6cbc", "X", "aR", "aS", false);
    private static final VersionTable T_164 = derive16("b1.6.4", "b5d3bdb8a7b12d163651f4787ac6ca14689aab9e", "X", "aR", "aS", false);
    private static final VersionTable T_165 = derive16("b1.6.5", "90ed9854b43c4d031ed07381ea3ae3071a8bba6f", "Y", "aS", "aT", true);
    private static final VersionTable T_166 = derive16("b1.6.6", "f95fe05711d09553ca2a9089f981741c13d6b8c4", "Y", "aS", "aT", true);
    // [L-65 六刀，账本 §72] 全覆盖批产 b1.7 带批（L-13）四版=derive17 单源派生面
    // 随 build173 硬编码退役，b1.7.3/b1.7/b1.7_01/b1.7.2 四件 JSON 承接
    // （零断代判决原文见各件 provenance；对榫=A2Table173Test/A2Table17FamilyTest 换轨）。
    // [L-65 七刀，账本 §73] 全覆盖批产 b1.8 带批（L-14）三版=build181/derive18
    // 单源派生面随硬编码退役，b1.8.1/b1.8/b1.8-pre2 三件 JSON 承接
    // （零断代判决原文=各件 provenance；对榫=A2Table181Test/A2Table18FamilyTest 换轨）。
    // pre1 两件=独立混淆映射带（L-16 取证批，TARGETS_18pre1 组）不在本刀。

    // [L-65 八刀，账本 §74] b1.9-pre 带六版（L-15 TinyAnchor/无 tiny 直建+1350
    // reupload 派生）+RC 带四版（rc1+rc2 三构建）=build19pre2/build19pre3/
    // build19pre1/build19pre5/build19pre6/build100rc1/build100rc2+
    // derive19pre3_1350/derive100rc2_1649/derive100rc2_1656 十字段十方法随硬编码
    // 退役，b1.9-pre1/b1.9-pre2/b1.9-pre3-1350/b1.9-pre3-1402/b1.9-pre5/b1.9-pre6+
    // 1.0.0-rc1/1.0.0-rc2-1633/1.0.0-rc2-1649/1.0.0-rc2-1656 十件 JSON 承接
    // （断代/reupload/三方全等判决原文=各件 provenance；对榫=A2Table19pre2Test/
    // A2Table19pre3Test+A2Table19PreFamilyTest/A2TableRcFamilyTest 换轨）。

    // [全覆盖批产 2026-11-28 b1.8-pre1 取证批 L-16] L-14 留案翻正：pre1 两件=
    // TinyAnchor 直建（spec18=b1.8.1 活体锚 genspec 63 槽+MCP 稳定名扩展 21 槽，
    // 回灌 181 校准逐槽全等=产线自证；两件 PASS=97 零 MISS+互查 99 键全同=
    // 单映射两构建）。身份面四断代 vs 181：entityClassG kj→ki/healthF bz→bx/
    // hudDebugGateF E→D/invF as→e；XP 面 sz 右移 aX/aY/aZ/ay/aG→aT/aU/aV/au/aC
    // （field_35xxx 稳定名对榫）；saveNullArgOk=TRUE（ru.a(ZLnx;)V javap @14/@30
    // ifnull 双点两件同体）。单源=锚库 b1.8-pre1-1.json；1350 式派生=pre1-2。
    private static final VersionTable T_18pre1_1 = build18pre1();
    private static final VersionTable T_18pre1_2 = derive18pre1_2();

    // 全覆盖批产 Alpha a1.2 子带批转正（2026-11-28，L-17）：a1.2.3 系四件+
    // a1.2.5 五版=TinyAnchor 直建终账锚（registry/fingerprints/a1.2.3*.json/
    // a1.2.5.json，specA12=a1.2.0 内建表 dump 反射转写 genspec+MCP 稳定名手工
    // 修正，回灌 a1.2.0 校准逐槽全等=产线自证）。alpha 结构断代群 vs beta 带：
    // 无 WorldInfo（时间/出生点六槽宿主=World）/无 BiomeGenBase（群系面=
    // WorldChunkManager→MobSpawnerBase 顶替）/无 TE 容器-药水-XP-饥饿-gamemode-
    // sleep 面（14 op UNSUPPORTED 实钉）/mob=fb concrete 在册（与 beta 带
    // mob:null 断代反向）。a1.2.3 系四件同映射（草稿互查全等）；a1.2.5=
    // entityClassG lv+pig oo/zombie ns+IProgress pt 三delta。a1.2.6 交叉验证
    // 通过（vs 老 B5 锚 targets 面）但老锚保留原样不覆盖（schema 兼容）。
    private static final VersionTable T_123 = build123();
    private static final VersionTable T_123_01 = derive123("a1.2.3_01", "1d46e65022f3a7cf4b8ad30ee5a8d52b3b2b9486");
    private static final VersionTable T_123_02 = derive123("a1.2.3_02", "dc61158e1df763f87483abb6ab540dc1c42e63c4");
    private static final VersionTable T_123_04 = derive123("a1.2.3_04", "7f60cb9d0d40af20001d15287b78aa26a217a910");
    private static final VersionTable T_125 = build125();

    // 全覆盖批产 Alpha a1.1 子带批转正（2026-11-28，L-18）：a1.1.0-1/-2+a1.1.2
    // 三版=TinyAnchor 直建终账锚（a1.1.0-1/-2 互查全等=同映射；a1.1.2 与
    // a1.1.2_01 转正件全同形=钩组经表 hookSpecs 承接，L-65 四刀起 TARGETS_1121
    // 退役、a1.1.2_01 件 JSON 路，账本 §68）。specA11=a1.1.2_01 表 dump
    // +genspec v1.1.1 tiny+MCP 稳定名修正 7 槽，回灌校准逐槽全等+mob=ek 全等。
    // a1.1.0 断代：IProgress nu→nt（saveWorldDesc）+pig mu；a1.1.2=pig mv 其余
    // 同 1121。LOAD_WORLD 两参形 a(Lcn;String;)V ENTRY（a1.2 起三参断代反向）。
    private static final VersionTable T_110_1 = build110();
    private static final VersionTable T_110_2 = derive1102();
    private static final VersionTable T_112 = build112();

    private static final Map<String, VersionTable> BY_ID = new HashMap<String, VersionTable>();
    private static final Map<String, VersionTable> BY_SHA1 = new HashMap<String, VersionTable>();

    static {
        VersionTable[] tables = { T_1501, T_1401, T_16,
                T_161, T_162, T_163, T_164, T_165, T_166,
                T_18pre1_1, T_18pre1_2,
                T_123, T_123_01, T_123_02, T_123_04, T_125,
                T_110_1, T_110_2, T_112 };
        for (VersionTable t : tables) {
            BY_ID.put(t.versionId, t);
            BY_SHA1.put(t.jarSha1, t);
        }
        // [L-65 五刀，账本 §71] a1.2.0/b1.2_02 双态别名腿随 T_120/T_1202 硬编码
        // 退役迁至 JSON 装载后补挂（见下），主 sha 登记由装载循环承接。
        // B5：JSON 运行时装载（agent 资源 fingerprints/*.json，schema=mca-runtime-v1，
        // 见 FingerprintLoader）。硬编码优先——已有硬编码表的 versionId/SHA1 不采纳
        // JSON 表（防回归）；未知版行为不变（无表=activate false→回退默认）。
        List<VersionTable> json = FingerprintLoader.loadAll();
        for (int i = 0; i < json.size(); i++) {
            VersionTable t = json.get(i);
            if (BY_ID.containsKey(t.versionId) || BY_SHA1.containsKey(t.jarSha1)) {
                MCWorldAgent.logTransform("VERSION-JSON-SKIP id=" + t.versionId
                        + " hardcoded-wins");
                continue;
            }
            BY_ID.put(t.versionId, t);
            BY_SHA1.put(t.jarSha1, t);
            MCWorldAgent.logTransform("VERSION-JSON-LOADED id=" + t.versionId
                    + " sha=" + t.jarSha1);
        }
        // [L-65 五刀，账本 §71] 两态别名腿 JSON 承接后补挂：a1.2.0 duplicate 陷阱
        // （详表 a1.2.0_02.md §0）=原始 2057 候选件 43ffc4de（内嵌 stamp=v1.2.0）
        // 与 manifest 件 8632ea71（_02，JSON 主表 jarSha1）7 class 签名级 diff 零
        // =两件同表，活体旁证批 el1257-* 验证映射无偏移；b1.2_02 两态同名版
        // （详表 b1.2_02.md §0）=LW 重打包件 093f371e（mainClass=Launch，1136276B，
        // sidecar 实拉）与纯独立构建件 551be326（JSON 主表 jarSha1）游戏类表同形
        // （借 b1.2 tiny 15/15 classlist 核验+方法级对榫+活体冒烟 el1202-* 复核）。
        // JSON 缺件=BY_ID null 跳过=主表同缺，响亮面由 GuardTest 资源闸兜底。
        VersionTable t120 = BY_ID.get("a1.2.0");
        if (t120 != null) {
            BY_SHA1.put("43ffc4de410512c3ca10dd5cd9812ea5df5dc0ed", t120);
        }
        VersionTable t1202 = BY_ID.get("b1.2_02");
        if (t1202 != null) {
            BY_SHA1.put("093f371e1a05d89664cfb8068d607953687d5d94", t1202);
        }
        // [L-65] 0327 硬编码退役：默认表=运行时 JSON 件（VersionResolver 的
        // DEFAULT_ID 回退同走此表；未知 jar 指纹五项全中门仍在，错版错钩不可能）。
        // 限定名=豁免前向引用规则（active 声明在本块之后）。
        VersionRegistry.active = BY_ID.get("inf-20100327");
        if (VersionRegistry.active == null) {
            MCWorldAgent.logTransform("VERSION-DEFAULT-MISS inf-20100327 runtime JSON absent");
        }
    }

    /** 激活表（L-65 起默认=运行时 JSON 0327 件——static 块尾赋值；
     *  VersionResolver 命中后切换。JSON 缺失=active null+VERSION-DEFAULT-MISS
     *  响亮日志，GuardTest 资源闸兜底，账本 §65 判决）。 */
    private static volatile VersionTable active;

    public static VersionTable current() {
        return active;
    }

    public static String currentVersionId() {
        return active.versionId;
    }

    /** 按版本 id 激活；未知 id=false 不动激活态（调用方回退默认表）。 */
    public static boolean activate(String versionId) {
        VersionTable t = BY_ID.get(versionId);
        if (t == null) {
            return false;
        }
        active = t;
        return true;
    }

    /** 按原始 jar SHA1 查表（戒律 14 严格指纹；无匹配=null）。 */
    public static VersionTable byJarSha1(String sha1LowerHex) {
        return sha1LowerHex == null ? null : BY_SHA1.get(sha1LowerHex);
    }

    /** B5：按版本 id 查表（HookTargets JSON 钩组构造消费；无表=null）。 */
    public static VersionTable byVersionId(String versionId) {
        return versionId == null ? null : BY_ID.get(versionId);
    }

    /**
     * b1.5_01 表（Beta 1.5_01，天气/群系首例版——活体批转正 2026-11-28，仿
     * b1.9-pre2 锚库件体例）。值源=锚库 java/agent/registry/fingerprints/b1.5_01.json
     * （mca-fingerprint-v1 草稿锚，A2Table1501Test 逐槽对榫在案）；取证=
     * docs/compatibility/verscan/b1.5_01.md + %TEMP%\mcaut\exp\b1501\
     * （javap 全量 9052 行+et_c/mc_c/tl_c 定向 -c+client.tiny 直钉；件 SHA1
     * e2a692e5… 对榫版本索引行 L362）。三大边界判决：①WorldInfo 架构确立版
     * （et 不再持 time/seed/spawn——dy 承载全 private，字母与 173 ei 全同）；
     * ②天气引入首例（et 四浮值 B/C/D/E+dy 持久化四键 l/m/n/o 小写 NBT；
     * ⑰批 javap -c 裁决 C=rainStrength/E=thunderStrength——getter 错位自食已销案）；
     * ③saveWorld 无 1 参包装世代（仅 a(ZLwr;)V 双参实体，wr null 守卫 @14/@30
     * 实锤——173/181/pre2 包装配方不适用，WorldOps (false,null) 双参分支）。
     * vs 173 字母断代（详表 note）：World fd→et、Entity sn→rj、EntityLiving
     * ls→kw、EntityPlayer gs→gh、InventoryPlayer ix→ih、ItemStack iz→ii、
     * Item gm→gb、EntityList jc→ik、GuiIngame uq→tl、WorldInfo ei→dy、
     * IProgressUpdate yb→wr。pos 面整体左移两位（aK..aR vs 173 aM..aT——
     * 严禁借表；+1/版规律 1301=aI..→1401=aJ..→1501=aK..→16=aL..→173=aM..）。
     * iframes=null（kw 无 heartsLife；⚠️rj.by=skinUrl 撞车位陷阱）→invulnerable
     * UNSUPPORTED。RUN_TICK=j（⚠️173/181/pre2=k 断代——j→k 翻面下界=b1.7，
     * V-5 批 b1.6 复验后修正为 b1.6=k/1501=j）。
     */
    private static VersionTable build1501() {
        VersionTable t = new VersionTable();
        t.versionId = "b1.5_01";
        t.blockClassG = "to"; // Block 类（static to[] 字段=m，87 实例字段，姊妹仓交叉对榫；⚠️ 撞车：to 在 pre2=BlockCauldron 死代码件，跨 JVM 无碍禁复用）
        t.family = "G3"; // 扁平散件+未混淆主类（G3-beta，173 同族）
        t.jarSha1 = "e2a692e5e8160c84b29c834ecbf398618db9749c"; // 对榫版本索引 L362

        // World 写读面（et；详表 §2 javap 实锤）
        t.setBlockM = "e";        // e(IIII)Z setBlockWithNotify（⚠️173=f/1401=e/16=f）
        t.getBlockM = "a";        // a(III)I ✓历代同字母
        t.getMetaM = "e";         // e(III)I getBlockMetadata（同字母异描述符共存）
        t.setMetaSilentM = "d";   // d(IIII)V setBlockMetadata（⚠️16=e(IIII)Z 断代）
        t.getLightM = "l";        // l(III)I（⚠️173=n/16=n 断代）
        t.teGetM = "b";           // b(III)Lnx;（TileEntity=nx）
        t.saveWorldM = "a";       // a(ZLwr;)V 双参实体——⚠️ 无 1 参 public 包装
        t.saveWorldDesc = "(ZLwr;)V"; // （173/181/pre2 包装配方不适用；wr null 守卫
                                  // @14/@30 实锤；a(Z)Z=TickUpdates 禁钩同形预避）
        // WorldInfo 架构确立版（判决①）：字段在 dy 非 et——
        t.getWorldInfoM = "x";    // et.x()Ldy; getWorldInfo（⚠️1401=w 断代/16=x 同）
        t.worldTimeF = "e";       // dy.e:J=worldTime（NBT "Time"）
        t.randSeedF = "a";        // dy.a:J=randomSeed（NBT "RandomSeed"）
        t.spawnXF = "b";          // dy.b/c/d:I=SpawnX/Y/Z（五版同形链）
        t.spawnYF = "c";
        t.spawnZF = "d";

        // 玩家/实体定位面（Entity=rj；档位三：World 无玩家直字段）
        t.playerF = null;
        t.playerListF = "d";      // et public List d=playerEntities（1401/16 同字母）
        t.entityClassG = "rj";
        t.setPosRotM = "b";       // b(DDDFF)V ✓历代同字母同形
        t.setPosRotDesc = "(DDDFF)V";
        t.posXF = "aK";           // ⚠️ 左移两位 vs 173 aM..（NBT "Pos" 配对）
        t.posYF = "aL";
        t.posZF = "aM";
        t.motXF = "aN";           // NBT "Motion" 配对
        t.motYF = "aO";
        t.motZF = "aP";
        t.yawF = "aQ";            // NBT "Rotation" 配对
        t.pitchF = "aR";
        t.healthF = "W";          // kw.W public int（⚠️173=Y/1401=V/16=Y 洗牌链）
        t.iframesF = null;        // kw 无 heartsLife（⚠️rj.by=skinUrl 撞车位勿混）
                                  // →invulnerable UNSUPPORTED

        // HUD 面（GuiIngame=tl；门读面两点 @117 jz.A=thirdPersonView/@1142
        // jz.B=showDebugInfo——偏移与 173 逐位同形；主类 h/p/y 字母同 173）
        t.hudPlayerF = "h";
        t.hudFontF = "p";         // ⚠️173=q 断代（fontRenderer=p(Lrf)）
        t.hudSettingsF = "y";     // gameSettings=y(Ljz)
        t.hudDebugGateF = "B";    // jz.B=showDebugInfo（非 173 kv.B=showFPS 语义——
                                  // 同字母异名陷阱在案）
        t.hudXyzPaint = Boolean.FALSE; // a1.2.3 边界线（§5.1）：F3 自带坐标=注入免做

        // 物品栏面（EntityPlayer=gh.f→ih；⚠️ invF=f 同 1401/173=c 断代）
        t.invF = "f";
        t.invMainF = "a";         // ih.a=mainInventory[ii]
        t.invArmorF = "b";
        t.invCurF = "c";          // ⚠️ ih.d=player 回指非 cur（1401/16 同形陷阱）
        t.isCountF = "a";         // ii a=stackSize/c=itemID public、d=itemDamage private
        t.isIdF = "c";
        t.isDmgF = "d";
        t.addStackM = "a";        // ih.a(ii)Z addItemStackToInventory ✓
        t.itemClassG = "gb";      // ⚠️ 撞车位：1401 gb=EntityItem↔1501 gb=Item
        t.itemsF = "c";           // public static gb[] c ✓
        t.itemEntityG = "gz";     // EntityItem (et,DDD,ii)V（ii 无 (II)V——newStack (III)V）

        // 实体/世界事件面（⚠️ entityJoinedWorld/setEntityDead/entityList 三件
        // 与 173 同字母——1401 a/d/n 断代带止于 1501，16 亦 b/e/o 同形）
        t.explodeM = "a";         // a(Lrj;DDDF)Lpx;（返回值不消费）
        t.spawnEntityM = "b";     // b(Lrj;)Z entityJoinedWorld
        t.setEntityDeadM = "e";   // e(Lrj;)V
        t.entityListM = "o";      // o()List getLoadedEntityList
        t.entityTypeM = null;     // per-instance 命名面未钉（同族判决）
        t.entityListClassG = "ik"; // ⚠️ 撞车位：1401 ik=…↔1501 ik=EntityList
        t.entityListLookupM = "b"; // ik.b(rj)String static ✓同字母
        t.playSoundM = "a";       // a(DDD,String,F,F)V ✓

        // getinfo 面
        t.difficultyF = "l";      // et.l=difficultySetting（⚠️1401=j/16=q/173=q 洗牌）

        // D8 天气面（判决②首例版：et 四浮值 protected——B/D=prev 拷贝槽、
        // C=rainStrength/E=thunderStrength（⑰批 javap -c 裁决，getter 错位自食销案）；
        // dy 旗标 setter b(Z)V→l:Z=raining/a(Z)V→n:Z=thundering 全 public
        // （四版 dy/ei/rl/sx 同形）——T1 双写机制直接适用）
        t.capWeather = Boolean.TRUE;
        t.rainStrF = "C";         // et.C=rainingStrength protected float
        t.thunderStrF = "E";      // et.E=thunderingStrength protected float
        t.wiSetRainM = "b";       // dy.b(Z)V setIsRaining
        t.wiSetThunderM = "a";    // dy.a(Z)V setIsThundering

        // 未钉面（同族判决：light6/observers 三件套未钉→setmeta 静默面走
        // setMetaSilentM；genscatter 散布器未钉）
        t.light6M = null;
        t.observersF = null;
        t.scatterClassG = null;

        // TE 容器面（⑲批真 jar javap 对榫：la=IInventory a()I/d_(I)Lii/a(ILii)V；
        // rg=TileEntityFurnace public a/c+private ii[] h；iy=TileEntityChest
        // private ii[] a 27 槽——a 撞数组字段形，getFurnace int 门天然区分）
        t.invSizeM = "a";
        t.invGetM = "d_";         // ⚠️1401=c_ 断代（尾下划线链 1301/1401 c_→1501/16 d_）
        t.invSetM = "a";
        t.teBurnF = "a";          // rg.a=furnaceBurnTime public int
        t.teCookF = "c";          // rg.c=furnaceCookTime public int

        // h10 批 sleep 面（⑲批钉面：gh.b(III)Lco;=sleepInBedAt 四门 e→b→c→d
        // （gh_disasm 实锤：O()Z||!W()Z→co.e/et.o:Lvr;.c:Z→co.b/et.f()Z→co.c/
        // 距 aK/aL/aM 3/2/3→co.d；OK 尾 x=true(Sleeping protected)/b=0/
        // a:Lbk;=new bk/动量 aN-aP 清零/!et.v→et.y()V/返 co.a）、
        // gh.a(ZZZ)V=wakeUpPlayer（a:Lbk; ifnull @24 null-safe）。
        // ⚠️ tick NPE 红线：gh.am()Z 裸解引用 a:Lbk;——T2 裸字段配方退役，
        // 写面恒走 b(III) API（173 崩溃活体实锤同构，FakeOps1501Test 假件复刻）。
        // updateAllPlayersSleepingFlag=et.y()V（1401=x 断代；173/16=y 同）。
        t.capSleep = Boolean.TRUE;
        t.sleepInBedM = "b";
        t.wakeUpM = "a";
        t.sleepOkF = "a";         // co.a=EnumStatus OK（1401 cb/16 cu 同字母 a）

        // grow 面（骨粉 id 未钉——同 173 惯例 UNSUPPORTED）
        t.idCrops = null;
        t.idSapling = null;
        t.cropsRipeMeta = null;

        // biome 面（判决群系首例版：三锚链 et.a()Lwl→wl.a(II)Ljj→jj.m:String
        // 全 public；⚠️ biomeNameF=m——173=n 断代，16=n 亦漂移）
        t.biomeWcmM = "a";        // et.a()Lwl; getWorldChunkManager
        t.biomeAtM = "a";         // wl.a(II)Ljj; getBiomeGenAt ✓
        t.biomeNameF = "m";       // jj.m=biomeName public String

        // spawn 白名单（EntityList=ik 注册表+tiny 直钉，ctor (et)V 全中；
        // tnt=pw (et,DDD)V DDD 型同 173 fallback；giant=mx 构造健在；
        // mob=ht=EntityCreature public 非 abstract（181 abstract 断代未到））
        t.mobClasses.put("pig", "va");
        t.mobClasses.put("sheep", "dd");
        t.mobClasses.put("creeper", "fq");
        t.mobClasses.put("skeleton", "fg");
        t.mobClasses.put("zombie", "ts");
        t.mobClasses.put("spider", "cg");
        t.mobClasses.put("tnt", "pw");
        t.mobClasses.put("giant", "mx");
        t.mobClasses.put("mob", "ht");

        return t;
    }

    /**
     * b1.4_01 表（Beta 1.4_01，睡眠面在位但天气/群系双 UNSUPPORTED 的下界锚版；
     * 活体批转正 2026-11-28，仿 build1501 体例）。值源=锚库
     * java/agent/registry/fingerprints/b1.4_01.json（mca-fingerprint-v1 草稿锚，
     * A2Table1401Test 逐槽对榫在案）；取证=docs/compatibility/verscan/b1.4_01.md
     * + %TEMP%\mcaut\exp\b1401\（javap 全量 9903 行+eb_c/mc_c/qv_c/ob_c 定向
     * -c+client.tiny 三级直钉；件 SHA1 6f157f26… 对榫版本索引行 L360）。
     * 四大边界判决入表：①天气下界自证（eb 无 B/C/D/E 浮值+dj 无天气键）
     * →capWeather=FALSE 四 null 槽；②群系下界=b1.5_01（源树零 BiomeGen*，
     * tq=前群系气候件非群系链）→biome 三 null 槽；③GiantZombie 未到世
     * →mobClasses.giant=null；④worldTime=dj e:J 五版同形（W-3 复验补记）。
     * vs 1501 断代重点（严禁借表）：World=eb/Entity=pb/EntityLiving=jm/
     * EntityPlayer=fm/WorldInfo=dj（取用器 w——同形陷阱勿抄 1501 x）；
     * pos 面左移一位 aJ..aQ（+1/版规律 1301=aI..→1401=aJ..→1501=aK..）；
     * entityJoinedWorld=a/setEntityDead=d/entityList=n（1501 b/e/o 断代带——
     * 16 回摆 1501 字母，1401 独异）；getWorldInfoM=w（1501=x/16=x）；
     * invGetM=c_（1301/1401 c_→1501/16 d_ 尾下划线链）；hudDebugGateF=A
     * （is.A=showDebugInfo——1501 jz.B 断代，W-7 同字母同义链在 1401 翻面）；
     * health=jm V（1501=W/173=Y）；difficulty=eb j（1501=l/16=q）。
     * 睡眠面（边界批 W-9+tiny 终核）：fm 三槽 a:Z/c:I/b:Lay; private
     * （与 1501 x/b/a 全不同）；四门序同 1501 形 e→b→c→d；EnumStatus cb
     * a=OK；isPlayerSleeping=M()Z（⚠️边界批 §2 勘误：N()Z=isPlayerFullyAsleep，
     * isEntityAlive=pb.U()Z）。saveWorld 断代带延续：a(ZLtw;)V 双参实体无包装
     * （tw null 守卫 @14/@30 同 1501 位形；a(Z)Z=TickUpdates 禁钩预避）；
     * saveLevel=A()V（1501=D 断代）。RUN_TICK=j（173=k 断代同 1501 字母，
     * eb.l:()V 调用点 @1209 实锤）。撞车位实录入注：rj/gb/fg/iy/rg/jj 六件
     * 跨代异义——严禁跨表借字母。
     */
    private static VersionTable build1401() {
        VersionTable t = new VersionTable();
        t.versionId = "b1.4_01";
        t.blockClassG = "ra"; // Block 类（static ra[] 字段=m，87 实例字段，姊妹仓交叉对榫）
        t.family = "G3"; // 扁平散件+未混淆主类（G3-beta，1501/173 同族）
        t.jarSha1 = "6f157f26955c35006c1afa8b0479e0ce785fb864"; // 对榫版本索引 L360

        // World 写读面（eb；b1.4_01.md §2 javap+tiny 实锤）
        t.setBlockM = "e";        // e(IIII)Z setBlockWithNotify（1501 同字母；16=f 断代）
        t.getBlockM = "a";        // a(III)I ✓历代同字母
        t.getMetaM = "e";         // e(III)I getBlockMetadata（同字母异描述符共存）
        t.setMetaSilentM = "d";   // d(IIII)Z setBlockMetadata（⚠️本代返回 boolean=
                                  // 源 L391；1501 d(IIII)V 断代——WorldOps getMethod
                                  // 名+四 int 形解析不依赖返回型，setmeta OK 判决成立）
        t.getLightM = "l";        // l(III)I getBlockLightValue（1501 同字母；16=n 断代）
        t.teGetM = "b";           // b(III)Lma;（TileEntity=ma）
        t.saveWorldM = "a";       // a(ZLtw;)V 双参实体——无 1 参 public 包装
        t.saveWorldDesc = "(ZLtw;)V"; // （断代带与 1501 同形：tw null 守卫 @14/@30
                                  // 两处齐全；a(Z)Z=TickUpdates 禁钩同形预避；
                                  // saveLevel=A()V 1501=D 断代经 sr 落 level.dat）
        // WorldInfo 架构（dj 承载五 private 槽；⚠️ 取用器 w——同形陷阱勿抄 1501 x）
        t.getWorldInfoM = "w";    // eb.w()Ldj; getWorldInfo（1501=x/16=x 断代）
        t.worldTimeF = "e";       // dj.e:J=worldTime（NBT "Time"，判决④五版同形）
        t.randSeedF = "a";        // dj.a:J=randomSeed（NBT "RandomSeed"）
        t.spawnXF = "b";          // dj.b/c/d:I=SpawnX/Y/Z（tiny 命名全中）
        t.spawnYF = "c";
        t.spawnZF = "d";

        // 玩家/实体定位面（Entity=pb；档位三：World 无玩家直字段）
        t.playerF = null;
        t.playerListF = "d";      // eb public List d=playerEntities（1501/16 同字母）
        t.entityClassG = "pb";
        t.setPosRotM = "b";       // b(DDDFF)V ✓历代同字母同形
        t.setPosRotDesc = "(DDDFF)V";
        t.posXF = "aJ";           // ⚠️ 左移一位 vs 1501 aK..（+1/版规律 1301=aI..
        t.posYF = "aK";           //   →1401=aJ..→1501=aK..→16=aL..→173=aM.. 严格成立）
        t.posZF = "aL";
        t.motXF = "aM";
        t.motYF = "aN";
        t.motZF = "aO";
        t.yawF = "aP";
        t.pitchF = "aQ";
        t.healthF = "V";          // jm.V public int（1501=W/173=Y 洗牌链）
        t.iframesF = null;        // jm 无 heartsLife（同 1501 惯例）→invulnerable UNSUPPORTED

        // HUD 面（GuiIngame=qv；门读面两点 @117 is.z=thirdPersonView/@1142
        // is.A=showDebugInfo——偏移与 1501 tl 逐位同形；主类 h/p/y 字母同 1501）
        t.hudPlayerF = "h";
        t.hudFontF = "p";         // fontRenderer=p(ox) ✓同 1501
        t.hudSettingsF = "y";     // gameSettings=y(is) ✓
        t.hudDebugGateF = "A";    // ⚠️ is.A=showDebugInfo——1501 jz.B 断代
                                  // （W-7 同字母同义链在 1401 翻面，勿抄 1501 B）
        t.hudXyzPaint = Boolean.FALSE; // a1.2.3 边界线：F3 自带坐标=注入免做

        // 物品栏面（EntityPlayer=fm.f→hh；invF=f 同 1501/173）
        t.invF = "f";
        t.invMainF = "a";         // hh.a=mainInventory[hi]（四字母全同 1501）
        t.invArmorF = "b";
        t.invCurF = "c";          // ⚠️ hh.d=player 回指非 cur（同 1501 陷阱）
        t.isCountF = "a";         // hi a=stackSize/c=itemID public、d=itemDamage private
        t.isIdF = "c";
        t.isDmgF = "d";
        t.addStackM = "a";        // hh.a(hi)Z addItemStackToInventory ✓
        t.itemClassG = "fg";      // ⚠️ 撞车位：1401 fg=Item↔1501 fg=Skeleton
        t.itemsF = "c";           // public static fg[] c ✓
        t.itemEntityG = "gb";     // ⚠️ 撞车位：1401 gb=EntityItem↔1501 gb=Item
                                  // EntityItem (eb,DDD,hi)V（hi 仅 (III)V 无 (II)V 同形）

        // 实体/世界事件面（⚠️ 三件独异断代带：entityJoinedWorld=a/
        // setEntityDead=d/entityList=n——1501=b/e/o、16 回摆 1501 字母，1401 全不同）
        t.explodeM = "a";         // a(Lpb;DDDF)Lnq;（返回值不消费）
        t.spawnEntityM = "a";     // a(Lpb;)Z entityJoinedWorld（1501=b 断代）
        t.setEntityDeadM = "d";   // d(Lpb;)V（1501=e 断代）
        t.entityListM = "n";      // n()List getLoadedEntityList（1501=o 断代）
        t.entityTypeM = null;     // per-instance 命名面未钉（同族判决）
        t.entityListClassG = "hj"; // ⚠️ 撞车位：1401 hj=EntityList↔1501 hj=Render 系
        t.entityListLookupM = "b"; // hj.b(pb)String static ✓同字母
        t.playSoundM = "a";       // a(DDD,String,F,F)V ✓

        // getinfo 面
        t.difficultyF = "j";      // eb.j=difficultySetting（1501=l/16=q 洗牌链）

        // D8 天气面（判决①下界自证 UNSUPPORTED）：eb 无 B/C/D/E 浮值字段+
        // dj 无 raining/rainTime/thundering/thunderTime 键（b1.5_01.md 首例判决
        // 负半轴实锤）——capWeather=FALSE，四槽 null 响亮。
        t.capWeather = Boolean.FALSE;
        t.rainStrF = null;
        t.thunderStrF = null;
        t.wiSetRainM = null;
        t.wiSetThunderM = null;

        // 未钉面（同族判决：light6/observers 三件套未钉→setmeta 静默面走
        // setMetaSilentM；genscatter 散布器未钉）
        t.light6M = null;
        t.observersF = null;
        t.scatterClassG = null;

        // TE 容器面（真 jar javap+tiny 对榫：jp=IInventory a()I/c_(I)Lhi/a(ILhi)V；
        // ⚠️ 取件字母 c_（1301/1401 c_→1501/16 d_ 尾下划线链，严禁按 1501 抄 d_）；
        // oy=TileEntityFurnace public a/c+private hi[] h（与 1501 rg 全同字母）；
        // hx=TileEntityChest private hi[] a 27 槽——hx 无 public int a→
        // getFurnace int 类型门天然区分同形）
        t.invSizeM = "a";
        t.invGetM = "c_";
        t.invSetM = "a";
        t.teBurnF = "a";          // oy.a=furnaceBurnTime public int
        t.teCookF = "c";          // oy.c=furnaceCookTime public int

        // h10 批 sleep 面（边界批 W-9+tiny 终核：fm.b(III)Lcb;=sleepInBedAt
        // 四门 e→b→c→d（门1 !M()Z&&U()Z 源 L513/门2 sy.c:Z provider 旗/
        // 门3 eb.f()Z 白天/门4 距离 aJ/aK/aL 3/2/3；OK 尾 a=true(Sleeping
        // private)/c=0/b=new ay(x,y,z)/动量 aM-aO 清零/!eb.t→eb.x()V/返 cb.a）。
        // fm 三槽 a:Z/c:I/b:Lay; 全 private（与 1501 x/b/a 三字母全不同）。
        // ⚠️ 边界批 §2 勘误：fm.N()Z=isPlayerFullyAsleep（非 isEntityAlive——
        // isEntityAlive=pb.U()Z，1501=rj.W()Z）；isPlayerSleeping=M()Z。
        // wakeUpPlayer=a(ZZZ)V（b:Lay; ifnull null-safe 同 1501 @24 位形）。
        // tick NPE 红线：eb.x()V 黎明段裸解引用 b:Lay;——写面恒走 b(III) API
        // （FakeOps1401Test 假件复刻在案）。updateAllPlayersSleepingFlag=
        // eb.x()V（1501=y 断代）。
        t.capSleep = Boolean.TRUE;
        t.sleepInBedM = "b";
        t.wakeUpM = "a";
        t.sleepOkF = "a";         // cb.a=EnumStatus OK（1501 co/16 cu 同字母 a）

        // grow 面（骨粉 id 未钉——同 1501 惯例 UNSUPPORTED）
        t.idCrops = null;
        t.idSapling = null;
        t.cropsRipeMeta = null;

        // biome 面（判决②群系下界未到世 UNSUPPORTED：源树零 BiomeGen* 文件，
        // tq=WorldChunkManager 为前群系气温/湿度气候件 a(II)Lig;=MobSpawnerBase
        // 返回型系 retromcp 桩名错配，非群系链——三槽 null 响亮）
        t.biomeWcmM = null;
        t.biomeAtM = null;
        t.biomeNameF = null;

        // spawn 白名单（EntityList=hj 注册表+tiny 直钉，ctor (eb)V 全中；
        // tnt=np (eb,DDD)V 同 1501 型；⚠️ 判决③ giant=null 未到世（tiny 零命中）；
        // mob=gv=EntityCreature public 非 abstract（181 abstract 断代未到））
        t.mobClasses.put("pig", "si");
        t.mobClasses.put("sheep", "cq");
        t.mobClasses.put("creeper", "ex");
        t.mobClasses.put("skeleton", "eo");
        t.mobClasses.put("zombie", "re");
        t.mobClasses.put("spider", "bt");
        t.mobClasses.put("tnt", "np");
        t.mobClasses.put("giant", null); // 判决③：GiantZombie 未到世——require 响亮
        t.mobClasses.put("mob", "gv");

        return t;
    }

    /**
     * b1.6 表（Beta 1.6，天气/群系/giant 三判决全翻面在位+RUN_TICK j→k 翻面
     * 下界版；转正批 2026-11-28，仿 build1401 体例）。值源=锚库
     * java/agent/registry/fingerprints/b1.6.json（mca-fingerprint-v1 草稿锚，
     * A2Table16Test 逐槽对榫在案）；取证=%TEMP%\mcaut\exp\b16\（jar SHA1
     * ecc0288d… 对榫版本索引行 L363；javap 全量 9465 行+gq_c/fb_c/mc_c/uk_c
     * 定向 -c+sister 仓 client.tiny 类/方法级直钉）。⚠️⚠️ 头号警示：sister 仓
     * b1.6 client.tiny 字段面 ≠ .betacraft 真 jar——Entity 系错位一位（tiny
     * worldObj=aI/posX=aM ↔ 真 jar aH/aL，gq_c 门4 @50-84 |aL-x|>3 实锤+si 块
     * javap 复验）；本表全部字段字母以真 jar javap/反汇编为准，类字母面 tiny
     * 与真 jar 一致。类树：World=fb/Entity=si/EntityLiving=lo/EntityPlayer=gq/
     * EntityPlayerSP=da/WorldInfo=eg/GuiIngame=uk/IProgressUpdate=xs/
     * IInventory=ls/TileEntity=os。vs 1401/1501 断代重点（严禁借表）：pos
     * aL..aS（+1/版规律 1301=aI..→1401=aJ..→1501=aK..→16=aL..→173=aM..
     * 严格成立）；entityJoinedWorld=b/setEntityDead=e/entityList=o 三件全回摆
     * 1501 字母（1401 a/d/n 断代带止于 1501）；getWorldInfoM=x（1401=w 断代）；
     * invGetM=d_（1401 c_ 断代带止于 1401，严禁借表）；hudDebugGateF=B
     * （kr.B=showDebugInfo @1142——1401=A 翻面）；healthF=X（lo public int——
     * 活体勘误件，173=Y 非同字母；1401=V/1501=W 洗牌链 +1/版严格成立）；difficultyF=q（1401=j/1501=l 再洗牌）；
     * setBlockM=f/getLightM=n（1401/1501=e/l 断代）；setMetaSilentM=e(IIII)Z
     * （1501 d(IIII)V 断代回摆 boolean，与 getMetaM=e(III)I 同字母异描述符共存；
     * WorldOps 名+形解析不依赖返回型，setmeta OK 判决成立）。主类六字段全洗牌
     * （vs 1401/1501 弱断代在 16 翻脸）：theWorld=f（1401/1501=e）/thePlayer=
     * h:da（声明类型=EntityPlayerSP——1401/1501 声明 EntityLiving 断代）/
     * ingameGUI=v/gameSettings=z/fontRenderer=q/mcDataDir=Z。saveWorld 断代带
     * 延续：a(ZLxs;)V 双参实体无 1 参包装（xs null 守卫 @14/@30 与 1401 逐位
     * 同形；a(Z)Z=TickUpdates 禁钩同形预避；saveLevel=D()V private——1501
     * public D 访问位翻面注）。三边界判决全翻面（vs 1401）：①capWeather=TRUE
     * ——fb protected float j/l（fb.E()V 反汇编语义钉：eg.o()Z=getRaining→j/
     * eg.m()Z=getThundering→l，prev=i/k @242-245 lerp）+eg 天气键 l/n 在位+
     * setter b(Z)V/a(Z)V（1501 dy 同字母）；②biome 三锚 a/a/n 在位（fb.a()
     * Lxm;→xm.a(II)Ljz;→jz.n=biomeName——1501 wl/jj/m 字母漂移，判决②翻面）；
     * ③mobClasses.giant=np 已到世（EntityGiantZombie extends gx=EntityMob
     * concrete——1401 null/1501=mx 断代链，判决③翻面）。睡眠面（gq_c @0-329
     * 反汇编全套）：三槽 u protected:Z/b private:I/a private:Lbp;（⚠️tiny
     * u/a/v 错位件警示——真 jar 为准）；四门序 e→b→c→d 三版同形；OK 尾
     * u=true/b=0/a=new bp(x,y,z)/动量 aO-aQ 清零/!fb.B→fb.y()V/返 cu.a；
     * isPlayerSleeping=N()Z（1501=O 断代）/isEntityAlive=si.W()Z（1501 同
     * 字母）；wakeUpPlayer=gq.a(ZZZ)V（@24 a:Lbp; ifnull null-safe）；tick
     * NPE 红线 am()Z 裸解引用 a:Lbp;（写面恒走 b(III) API，FakeOps16Test 假件
     * 复刻在案）；remote 旁路=fb.B:Z public（链 1401 t→1501 v→16 B→173 B，
     * 门位三版同构=仅 OK 尾/wake/tick 黎明段）。RUN_TICK=k()V（⚠️1401/1501=
     * j 断代——j→k 翻面下界提前至 b1.6 实锤，173=k 同字母；fb.l()V 调用点
     * mc_c @1260）。撞车位实录（严禁跨表借字母）：16 hj=EntityItem↔1501
     * hj=EntityList；16 iz=EntityList↔1401 iz=Render 系；16 np=EntityGiant
     * Zombie↔1401 np=TNTPrimed；16 gq=EntityPlayer↔1501 gq=Item；16 dj=
     * EntitySheep↔1401 dj=WorldInfo；16 fp=EntitySkeleton↔1501 fp=ItemStack；
     * 16 cl=EntitySpider↔181 cl=ItemStack；16 sf=TileEntityFurnace↔1401
     * sf=Hell。
     */
    private static VersionTable build16() {
        VersionTable t = new VersionTable();
        t.versionId = "b1.6";
        t.blockClassG = "un"; // Block 类（static un[] 字段=m，86 实例字段；⚠️ 撞车：gk 在 0629=Block 在本代=Item，逐代钉死禁复用）
        t.family = "G3"; // 扁平散件+未混淆主类（G3-beta，1501/1401/173 同族）
        t.jarSha1 = "ecc0288d218fd7479027a17c150cbf283fa950a1"; // 对榫版本索引 L363

        // World 写读面（fb；b16 javap+tiny 实锤）
        t.setBlockM = "f";        // f(IIII)Z setBlockWithNotify（⚠️1401/1501=e 断代）
        t.getBlockM = "a";        // a(III)I ✓历代同字母
        t.getMetaM = "e";         // e(III)I getBlockMetadata（同字母异描述符共存）
        t.setMetaSilentM = "e";   // e(IIII)Z setBlockMetadata（⚠️1501 d(IIII)V 断代回摆
                                  // boolean 同 1401 形；d(IIII)V=setBlockMetadataWithNotify
                                  // 不消费；WorldOps 名+形解析不依赖返回型）
        t.getLightM = "n";        // n(III)I（⚠️1401/1501=l 断代）
        t.teGetM = "b";           // b(III)Los;（TileEntity=os——1401 ma/1501 nx 断代）
        t.saveWorldM = "a";       // a(ZLxs;)V 双参实体——⚠️ 无 1 参 public 包装
        t.saveWorldDesc = "(ZLxs;)V"; // （断代带 b1.4→b1.6 延续：xs null 守卫 @14/@30
                                  // 与 1401 逐位同形；前置 v:Lcj; 旗；a(Z)Z=
                                  // TickUpdates 禁钩同形预避；saveLevel=D()V private）
        // WorldInfo 架构（eg 承载五 private 槽；取用器 x 同 1501——1401=w 断代）
        t.getWorldInfoM = "x";    // fb.x()Leg; getWorldInfo（1401=w/1501=x）
        t.worldTimeF = "e";       // eg.e:J=worldTime（NBT "Time"，五版同形链）
        t.randSeedF = "a";        // eg.a:J=randomSeed（NBT "RandomSeed"）
        t.spawnXF = "b";          // eg.b/c/d:I=SpawnX/Y/Z（五版同形链）
        t.spawnYF = "c";
        t.spawnZF = "d";

        // 玩家/实体定位面（Entity=si；档位三：World 无玩家直字段）
        t.playerF = null;         // fb 无玩家直字段（同族判决）
        t.playerListF = "d";      // fb public List d=playerEntities（三版稳定）
        t.entityClassG = "si";
        t.setPosRotM = "b";       // b(DDDFF)V ✓历代同字母同形
        t.setPosRotDesc = "(DDDFF)V";
        t.posXF = "aL";           // ⚠️真 jar 实锤 aL（sister tiny 错位一位 aM 勿借——
        t.posYF = "aM";           //   gq_c 门4 |aL-x|>3 实锤；+1/版规律 1301=aI..→
        t.posZF = "aN";           //   1401=aJ..→1501=aK..→16=aL..→173=aM.. 严格成立）
        t.motXF = "aO";
        t.motYF = "aP";
        t.motZF = "aQ";
        t.yawF = "aR";
        t.pitchF = "aS";
        t.healthF = "X";          // lo.X public int（⚠️活体勘误批 2026-11-28：原钉 Y 系
        // 抄 173 字母违 +1/版规律——1401=V/1501=W/16=X/173=Y。三重实锤：
        // NBT 写读双向 b(nq)/a(nq) ldc "Health"↔getfield/putfield X:I +
        // 构造器 bipush 10→X 保底 + heal clamp 20；活体反证=sethealth 写 Y
        // 心形 HUD 不动。Y=hurt 快照备份（attackEntityFrom @90 getfield X→
        // putfield Y），非 health 本尊）
        t.iframesF = null;        // 全 tiny 零 heartsLife 命中→invulnerable UNSUPPORTED
                                  // （同 1401/1501 惯例）

        // HUD 面（GuiIngame=uk；门读面两点 @117 kr.A=thirdPersonView/@1142
        // kr.B=showDebugInfo——偏移与 1401/1501 逐位同形；主类字段全洗牌见头注）
        t.hudPlayerF = "h";       // thePlayer=h:da（声明类型 EntityPlayerSP 断代）
        t.hudFontF = "q";         // fontRenderer=q(se)（1401/1501=p 断代）
        t.hudSettingsF = "z";     // gameSettings=z(kr)（1401/1501=y 断代）
        t.hudDebugGateF = "B";    // kr.B=showDebugInfo（1401 is.A 断代；1501 同侧 B）
        t.hudXyzPaint = Boolean.FALSE; // a1.2.3 边界线：F3 自带坐标=注入免做

        // 物品栏面（EntityPlayer=gq.c→iu；⚠️ invF=c——1401/1501=f 断代回摆 173 形）
        t.invF = "c";
        t.invMainF = "a";         // iu.a=mainInventory[36]（四字母三版全稳定）
        t.invArmorF = "b";
        t.invCurF = "c";          // ⚠️ iu.d=player 回指非 cur（1401/1501 同形陷阱）
        t.isCountF = "a";         // iw a=stackSize/c=itemID public、d=itemDamage private
        t.isIdF = "c";
        t.isDmgF = "d";
        t.addStackM = "a";        // iu.a(iw)Z addItemStackToInventory public ✓
        t.itemClassG = "gk";      // Item=gk（⚠️撞车位链，头注实录）
        t.itemsF = "c";           // public static gk[] c ✓
        t.itemEntityG = "hj";     // ⚠️ 撞车位：16 hj=EntityItem↔1501 hj=EntityList；
                                  // EntityItem (fb,DDD,iw)V（iw 仅 (III)V 无 (II)V——
                                  // javap 实锤，newStack dmg=0 等价配方前提）

        // 实体/世界事件面（⚠️ 三件全回摆 1501 字母：entityJoinedWorld=b/
        // setEntityDead=e/entityList=o——1401 a/d/n 断代带止于 1501）
        t.explodeM = "a";         // a(Lsi;DDDF)Lqs;（返回值不消费）
        t.spawnEntityM = "b";     // b(Lsi;)Z entityJoinedWorld
        t.setEntityDeadM = "e";   // e(Lsi;)V
        t.entityListM = "o";      // o()List getLoadedEntityList
        t.entityTypeM = null;     // per-instance 命名面未钉（同族判决）
        t.entityListClassG = "iz"; // ⚠️ 撞车位：16 iz=EntityList↔1401 iz=Render 系
        t.entityListLookupM = "b"; // iz.b(si)String static ✓字母 b 三版稳定
        t.playSoundM = "a";       // a(DDD,String,F,F)V ✓

        // getinfo 面
        t.difficultyF = "q";      // fb.q=difficultySetting（⚠️1401=j/1501=l 再洗牌）

        // D8 天气面（判决①翻面 OK 世代：fb protected float j/l——fb.E()V 反汇编
        // 语义钉死 eg.o()Z→j/eg.m()Z→l，prev=i/k；eg 天气键 l/n+setter b/a 在位，
        // 1501 dy 同字母——T1 双写机制直接适用）
        t.capWeather = Boolean.TRUE;
        t.rainStrF = "j";         // fb.j=rainingStrength protected float
        t.thunderStrF = "l";      // fb.l=thunderingStrength protected float
        t.wiSetRainM = "b";       // eg.b(Z)V setIsRaining
        t.wiSetThunderM = "a";    // eg.a(Z)V setIsThundering

        // 未钉面（同族判决：light6/observers 三件套未钉→setmeta 静默面走
        // setMetaSilentM；genscatter 散布器未钉）
        t.light6M = null;
        t.observersF = null;
        t.scatterClassG = null;

        // TE 容器面（真 jar javap+tiny 对榫：ls=IInventory a()I/d_(I)Liw;/a(ILiw;)V；
        // ⚠️ 取件字母 d_ 同 1501——1401 c_ 断代带止于 1401，严禁按 1401 抄 c_；
        // sf=TileEntityFurnace public a/c/b+private iw[] h 3 槽（三版同字母）；
        // jo=TileEntityChest private iw[] a 27 槽——无 public int a→getFurnace
        // int 类型门天然区分同形）
        t.invSizeM = "a";
        t.invGetM = "d_";
        t.invSetM = "a";
        t.teBurnF = "a";          // sf.a=furnaceBurnTime public int
        t.teCookF = "c";          // sf.c=furnaceCookTime public int

        // sleep 面（gq_c @0-329 反汇编全套：gq.b(III)Lcu;=sleepInBedAt 四门
        // e→b→c→d（门1 @1 N()Z||!W()Z→cu.e——isPlayerSleeping=N 1501=O 断代、
        // isEntityAlive=si.W()Z 1501 同字母；门2 @22 aH:fb→fb.t:wr.c:Z→cu.b；
        // 门3 @39 fb.f()Z→cu.c；门4 @50/67/84 |aL-x|>3|||aM-y|>2|||aN-z|>3→cu.d；
        // OK 尾 @272 u=true/@277 b=0/@291 a=new bp(x,y,z)/@298-306 动量清零/
        // @313 !fb.B:Z→fb.y()V/返 cu.a——门序三版同形判决复验通过）。
        // 三槽 u protected:Z/b private:I/a private:Lbp;（⚠️tiny u/a/v 错位件——
        // 真 jar javap 为准）。wakeUpPlayer=gq.a(ZZZ)V（@24 a:Lbp; ifnull
        // null-safe/@204 b=p1?0:100 偏移与 1401 逐位同形）。⚠️ tick NPE 红线：
        // w_() @33 invokespecial am()Z 裸解引用 a:Lbp;——写面恒走 b(III) API
        // （FakeOps16Test 假件复刻在案）。updateAllPlayersSleepingFlag=fb.y()V
        // （1401=x 断代、1501 同字母）。
        t.capSleep = Boolean.TRUE;
        t.sleepInBedM = "b";
        t.wakeUpM = "a";
        t.sleepOkF = "a";         // cu.a=EnumStatus OK（1401 cb/1501 co 同字母 a）

        // grow 面（骨粉 id 未钉——同 1501 惯例 UNSUPPORTED）
        t.idCrops = null;
        t.idSapling = null;
        t.cropsRipeMeta = null;

        // biome 面（判决②翻面 OK 世代：三锚链 fb.a()Lxm;→xm.a(II)Ljz;→jz.n:
        // String 全在位；⚠️ biomeNameF=n——1501 jj.m 字母漂移；BiomeGenHell=s）
        t.biomeWcmM = "a";        // fb.a()Lxm; getWorldChunkManager（与 a(III)I 共存）
        t.biomeAtM = "a";         // xm.a(II)Ljz; getBiomeGenAt（1501 wl.a 同形）
        t.biomeNameF = "n";       // jz.n=biomeName public String（javap 复验）

        // spawn 白名单（EntityList=iz 注册表+tiny 类级直钉，ctor (Lfb;)V 全中；
        // tnt=qr（(fb)V 在位实锤，(fb,DDD)V 面待活体复验）；⚠️ 判决③翻面
        // giant=np 已到世（EntityGiantZombie extends gx=EntityMob concrete——
        // 1401 null/1501=mx 断代链）；mob=if=EntityCreature public 非 abstract
        // （extends lo；181 abstract 断代未到，同 1501 ht 语义））
        t.mobClasses.put("pig", "vz");
        t.mobClasses.put("sheep", "dj"); // ⚠️ 撞车位：16 dj=EntitySheep↔1401 dj=WorldInfo
        t.mobClasses.put("creeper", "fz");
        t.mobClasses.put("skeleton", "fp"); // ⚠️ 16 fp=EntitySkeleton↔1501 fp=ItemStack
        t.mobClasses.put("zombie", "ur");
        t.mobClasses.put("spider", "cl");    // ⚠️ 16 cl=EntitySpider↔181 cl=ItemStack
        t.mobClasses.put("tnt", "qr");       // ⚠️ 16 np=EntityGiant↔1401 np=TNT 对偶撞位
        t.mobClasses.put("giant", "np");     // 判决③翻面：GiantZombie 已到世
        t.mobClasses.put("mob", "if");

        return t;
    }

    /**
     * b1.6 家族派生表（全覆盖批产试点转正批 2026-11-28）：单源=build16() 全 76 槽
     * +9 mob+钩能力面继承，覆写 versionId/jarSha1+语义锚槽；dblShift=true 时
     * si double 组同步右移（pos aM-aO/mot aP-aR）。1.6.1-1.6.4 传
     * X/aR/aS+false=零断代继承（SlotVerify 69/69 全绿）；1.6.5/1.6.6 传
     * Y/aS/aT+**true**=断代采纳（lo int 组 D→E/S→T/X→Y/Z→aa/aa→ab/ac→ad 与
     * si aD 起整段右移：double aD,aI-aQ→aE,aJ-aR、float aR-aU→aS-aV）。
     * 证据=SlotVerify v1 语义锚（java/agent/tools/SlotVerify.java，防移位假绿
     * 两案：pitchF=aS 字母假绿唯语义腿抓到=首案；「double 组不动」字母假绿被
     * b1.6.5 活体 getplayer 循环错位戳破=二案，工具已补 pos DLOAD 1/3/5→
     * PUTFIELD D 语义腿+mot 声明序布局腿）；活体复验腿（b1.6.5 已跑）=
     * sethealth 写 Y 回读+setlook aS/aT 转向+tp 错位对榫。
     */
    private static VersionTable derive16(String versionId, String jarSha1,
            String healthF, String yawF, String pitchF, boolean dblShift) {
        VersionTable t = build16();
        t.versionId = versionId;
        t.jarSha1 = jarSha1;
        t.healthF = healthF;
        t.yawF = yawF;
        t.pitchF = pitchF;
        if (dblShift) {
            // 活体翻案腿（b1.6.5 W1.6.5 批 2026-11-28）：si aD 起整段右移 +1——
            // javap 三版对拍 double aD,aI-aQ→aE,aJ-aR（float aR-aU→aS-aV 同批
            // 采纳）；SlotVerify 原判「double 组 aL-aQ 不动」=字母存在性假绿
            // （pos/mot 缺语义腿）。活体铁证=getplayer 回读 (x,y,z) 循环错位
            // (z,x,y)+motX≡posZ；tp(-100,68,103) 后回读 (103.5,-99.5,68.0) 逐位
            // 对榫。修正=pos aM/aN/aO、mot aP/aQ/aR（posZ 后三连 double 布局腿）。
            t.posXF = "aM";
            t.posYF = "aN";
            t.posZF = "aO";
            t.motXF = "aP";
            t.motYF = "aQ";
            t.motZF = "aR";
        }
        return t;
    }

    /** b1.8-pre1-1 内建表——G3 家族 TinyAnchor 直建（b1.8-pre1 取证批 L-16
     *  2026-11-28，L-14 留案翻正）。值源=锚库 b1.8-pre1-1.json（PASS=97 零 MISS，
     *  实 jar ASM 逐槽核验；spec18 回灌 b1.8.1 校准=build181 表逐槽全等实锤）。
     *  ⚠️ 独立映射带禁抄 181 表：World=ru/Entity=ki/EntityLiving=wc/WorldInfo=rk/
     *  GuiIngame=abi/Item=su/IProgressUpdate=nx/EP=sz（同字母巧合同位）；
     *  四断代实钉 entityClassG kj→ki/healthF bz→bx/hudDebugGateF E→D/invF as→e；
     *  XP 面 sz 右移 aX/aY/aZ/ay/aG→**aT/aU/aV/au/aC**（MCP field_35211/35210/
     *  35209/35214 稳定名对榫，181 tiny 同名行反查）；increaseLevelM ab→W；
     *  效果面 EntityLiving=wc 方法字母全同（a/f/a/b）唯 effectsMapF bR→bP、
     *  PotionEffect ade→add（Potion=ud 同字母）；饥饿 at→an、FoodStats kc→kb
     *  （四字段 a/b/c/d 同字母）；gameTypeF p 同字母；xpOrbClassG=bg 新钉
     *  （181 表留 null 的 EntityXPOrb 两件实 jar 同字母 bg——旁证 181 可后续补钉）。
     *  saveNullArgOk=TRUE：ru.a(ZLnx;)V 守卫 @14/@30 ifnull 双点 javap 实锤。
     *  mob 槽不登记：tz=EntityCreature pre1-1/pre1-2 双件 javap abstract 实锤
     *  （L-14 "pre1-2 起断代"说修正=EntityCreature 本体 pre1-1 已 abstract）。 */
    private static VersionTable build18pre1() {
        VersionTable t = new VersionTable();
        t.versionId = "b1.8-pre1-1";
        t.family = "G3";
        t.blockClassG = "lq";     // Block 类（tiny net/minecraft/src/Block=lq）
        t.jarSha1 = "81fe0f9ec4b1d9f861482e4bad2a076dd4ed3e44"; // 实算对榫（L-14 钉版）

        // World 写读面（ru；getBlock/getMeta/teGet/biomeWcm 声明位=IBlockAccess）
        t.setBlockM = "g";
        t.getBlockM = "a";
        t.getMetaM = "e";
        t.setMetaSilentM = "f";   // f(IIII)V setBlockMetadataWithNotify（181 同形；
        // genspec pat (IIII)Z 假红腿=1.7 带 v2.1 判决同族，手工注入）
        t.getLightM = "n";
        t.teGetM = "b";
        t.getWorldInfoM = "x";    // 181=x 同字母异代
        t.playSoundM = "a";
        t.spawnEntityM = "a";
        t.setEntityDeadM = "b";
        t.entityListM = "p";
        t.explodeM = "a";
        t.saveWorldM = "a";       // a(Lnx;)V public 包装 saveWorldIndirectly
        t.saveWorldDesc = "(Lnx;)V"; // IProgressUpdate ny→nx 断代（181=ny）
        t.difficultyF = "v";
        t.rainStrF = "o";
        t.thunderStrF = "q";
        t.playerListF = "i";
        // WorldInfo 面（rk）
        t.worldTimeF = "e";
        t.randSeedF = "a";
        t.spawnXF = "b";
        t.spawnYF = "c";
        t.spawnZF = "d";
        t.gameTypeF = "p";        // field_35920_p 稳定名对榫（181 同字母）
        t.wiSetRainM = "b";
        t.wiSetThunderM = "a";
        // Entity 定位面（ki；⚠️181=kj 断代）
        t.entityClassG = "ki";
        t.setPosRotM = "b";
        t.setPosRotDesc = "(DDDFF)V";
        t.posXF = "o";
        t.posYF = "p";
        t.posZF = "q";
        t.motXF = "r";
        t.motYF = "s";
        t.motZF = "t";
        t.yawF = "u";
        t.pitchF = "v";
        t.healthF = "bx";         // ⚠️ 181=bz 断代（wc 面）
        t.iframesF = "aa";        // heartsLife（181 同字母）
        // sleep 面（EP=sz 同字母巧合同位）
        t.sleepInBedM = "d";
        t.wakeUpM = "a";
        t.capSleep = Boolean.TRUE;
        t.sleepOkF = "a";
        // HUD 面
        t.hudPlayerF = "h";
        t.hudFontF = "q";
        t.hudSettingsF = "z";
        t.hudDebugGateF = "D";    // ⚠️ 181=E 断代（GameSettings.showDebugInfo）
        t.hudXyzPaint = Boolean.FALSE;
        // 物品栏面（sz 字段 as→**e** 断代；InventoryPlayer=ui/ItemStack=ul 同 181 字母）
        t.playerF = null;
        t.invF = "e";             // ⚠️ 181=as 断代
        t.invMainF = "a";
        t.invArmorF = "b";
        t.invCurF = "c";
        t.isCountF = "a";
        t.isIdF = "c";
        t.isDmgF = "d";
        t.addStackM = "a";
        t.itemClassG = "su";      // ⚠️ 181=sv 断代
        t.itemsF = "f";
        t.itemEntityG = "ee";
        t.entityListClassG = "um";
        t.entityListLookupM = "b";
        t.entityTypeM = null;
        // TE 容器面（IInventory=gl 同字母面；d_ 尾下划线链同 181）
        t.invSizeM = "a";
        t.invGetM = "d_";
        t.invSetM = "a";
        t.teBurnF = "a";
        t.teCookF = "c";
        // 群系链（BiomeGenBase=vh 同 181 字母位）
        t.biomeWcmM = "a";
        t.biomeAtM = "a";
        t.biomeNameF = "l";
        // XP 面（sz 右移断代群——field_35xxx 稳定名对榫，禁抄 181）
        t.capXp = Boolean.TRUE;
        t.xpF = "aT";             // field_35211_aX（181=aX）
        t.xpLevelF = "aU";        // field_35210_aY（181=aY）
        t.playerLevelF = "aV";    // field_35209_aZ（181=aZ）
        t.scoreF = "au";          // score 语义名（181=ay）
        t.xpCooldownF = "aC";     // field_35214_aG（181=aG）
        t.addXpM = null;          // 181 同判：无独立方法（内联）
        t.increaseLevelM = "W";   // func_35206_ab（181=ab；留档不消费）
        // 效果面（EntityLiving=wc；方法字母全同，map/参类断代）
        t.capEffect = Boolean.TRUE;
        t.addEffectM = "a";       // func_35165_a(Ladd;)V
        t.addEffectDesc = "(Ladd;)V";
        t.removeEffectM = "f";    // damageEntity(I)V MCP 误名实为 removePotionEffect（181 同字母）
        t.clearEffectsM = null;   // 181 同判：无清空面（逐 id 移除不连坐）
        t.isActiveEffectM = "a";  // func_35160_a(Lud;)Z（留档）
        t.getActiveEffectM = "b"; // func_35167_b(Lud;)Ladd;（留档）
        t.effectsMapF = "bP";     // ⚠️ 181=bR 断代（field_35170_bR 稳定名对榫）
        t.potionClassG = "ud";    // Potion 同字母
        t.potionEffectClassG = "add"; // ⚠️ 181=ade 断代
        t.potionEffectCtorDesc = "(III)V";
        t.xpOrbClassG = "bg";     // EntityXPOrb 新钉（两件实 jar 同字母 bg）
        // 饥饿面（FoodStats kc→kb；四字段 a/b/c/d 同字母）
        t.capHunger = Boolean.TRUE;
        t.foodStatsM = "an";      // ⚠️ 181=at 断代（func_35191_at 稳定名对榫）
        t.foodStatsClassG = "kb";
        t.foodLevelF = "a";       // field_35776_a
        t.foodSatF = "b";         // field_35774_b
        t.foodExhaustF = "c";     // field_35775_c（留档）
        t.foodTimerF = "d";       // field_35772_d（留档）
        // weather/gamemode 面（181 同字母位）
        t.capWeather = Boolean.TRUE;
        t.capGamemode = Boolean.TRUE;
        t.saveNullArgOk = Boolean.TRUE; // ru.a(ZLnx;)V 守卫 @14/@30 javap 实锤（本窗）
        // 结构断代 null 群（随 181 带：observers 换代+WorldGenMinable 异+作物面未钉）
        t.light6M = null;
        t.observersF = null;
        t.scatterClassG = null;
        t.idCrops = null;
        t.idSapling = null;
        t.cropsRipeMeta = null;
        // mob 槽不登记（tz=EntityCreature abstract 双件 javap 实锤）
        t.mobClasses.put("pig", "mw");
        t.mobClasses.put("sheep", "bx");
        t.mobClasses.put("creeper", "sm");
        t.mobClasses.put("skeleton", "sd");
        t.mobClasses.put("zombie", "abp");
        t.mobClasses.put("spider", "bh");
        t.mobClasses.put("tnt", "zd");
        t.mobClasses.put("giant", "hv");
        return t;
    }

    /** b1.8-pre1-2 内建表——b1.9-pre3-1350 同款单源派生（同映射两构建判决：
     *  两件 tiny SHA1 全同+草稿 99 键互查全等+四钩六元组全等；jar 体积差
     *  1890166/1893151=资源面非映射面）。件=%APPDATA%\.minecraft\versions\
     *  b1.8-pre1-2\b1.8-pre1-2.jar sha1=6789c69e…（L-14 钉版实算）。
     *  锚库=b1.8-pre1-2.json（tiny-anchor）。 */
    private static VersionTable derive18pre1_2() {
        VersionTable t = build18pre1();
        t.versionId = "b1.8-pre1-2";
        t.jarSha1 = "6789c69ede3aedf83b800c76bea56855d38a0afc"; // 实算对榫
        return t;
    }

    /** a1.2.3 内建表——Alpha a1.2 子带（L-17 2026-11-28，TinyAnchor 直建）。
     *  值源=锚库 a1.2.3.json（PASS=60 零 MISS，实 jar ASM 逐槽核验；specA12 回灌
     *  a1.2.0 校准逐槽全等=产线自证）。alpha 结构断代群（vs a1.2.0/beta 带）：
     *  ⚠️ 无 WorldInfo 类——worldTimeF=e/randSeedF=u/spawn m-n-o 宿主=World 直读
     *  （SLOT_TABLE 手工改宿主，非漏钉）；⚠️ 无 BiomeGenBase——群系三槽宿主=
     *  WorldChunkManager/MobSpawnerBase 顶替（func_4075_a/func_4073_a/biomeName）；
     *  TE 容器/药水/XP/饥饿/gamemode/sleep 面结构缺位=null（锚 capabilities
     *  UNSUPPORTED 14 键实钉）；mob=fb **concrete 在册**（spawn kind=mob OK，
     *  与 beta 带 mob:null 断代反向）；Entity lk→lu pos 右移 ap-aW→aw-be；
     *  explodeM DRIFT 采纳=func_12243_a 别名+返回 Explosion（非 void 基准形）。
     *  saveNullArgOk 未钉=null（alpha 包装守卫未取证，禁假绿）。 */
    private static VersionTable build123() {
        VersionTable t = new VersionTable();
        t.versionId = "a1.2.3";
        t.family = "G3"; // 扁平散件+未混淆主类（G3-alpha，a1.2.0 同族）
        t.blockClassG = "no"; // Block 类（tiny net/minecraft/src/Block=no）
        t.jarSha1 = "f4be258122cb62208b350cd2068685ad859bb447"; // 实算对榫

        // World 写读面（cx）
        t.setBlockM = "d";
        t.getBlockM = "a";
        t.getMetaM = "e";
        t.setMetaSilentM = "b"; // setBlockMetadataWithNotify (IIII)V
        t.getLightM = "j";
        t.teGetM = "b";
        t.playSoundM = "a";
        t.spawnEntityM = "a";
        t.setEntityDeadM = "d";
        t.entityListM = "k";
        t.explodeM = "a";       // func_12243_a(LEntity;DDDF)LExplosion; DRIFT 采纳
        t.saveWorldM = "a";     // a(Lps;)V public 包装（IProgress ph→ps 断代）
        t.saveWorldDesc = "(Lps;)V";
        t.difficultyF = "k";
        t.playerListF = "d";
        // World 直读面（alpha 无 WorldInfo——宿主=World 手工修正，非漏钉）
        t.worldTimeF = "e";
        t.randSeedF = "u";      // ⚠️ a1.2.0=v 断代
        t.spawnXF = "m";        // ⚠️ a1.2.0=n 断代（整体左移一位）
        t.spawnYF = "n";
        t.spawnZF = "o";
        // Entity 定位面（lu；⚠️ a1.2.0=lk pos ap-aW→aw-be 右移）
        t.entityClassG = "lu";
        t.setPosRotM = "b";
        t.setPosRotDesc = "(DDDFF)V";
        t.posXF = "aw";
        t.posYF = "ax";
        t.posZF = "ay";
        t.motXF = "az";
        t.motYF = "aA";
        t.motZF = "aB";
        t.yawF = "aC";
        t.pitchF = "aD";
        t.healthF = "J";        // EntityLiving.J（a1.2.0 同字母）
        t.iframesF = "be";      // ⚠️ a1.2.0=aW 断代
        // 物品栏面（EP=ea/InventoryPlayer=fo/ItemStack=fp——字母随 tiny）
        t.invF = "e";
        t.invMainF = "a";
        t.invArmorF = "b";
        t.invCurF = "d";
        t.isCountF = "a";
        t.isIdF = "c";
        t.isDmgF = "d";
        t.addStackM = "a";      // addItemStackToInventory(LEntityStack;)Z 别名腿
        t.itemClassG = "dw";    // ⚠️ a1.2.0=dr 断代
        t.itemsF = "c";
        t.itemEntityG = "en";
        t.entityListClassG = "fp";
        t.entityListLookupM = "b";
        // 群系链（alpha 顶替面：World.a()Lpb;→pb.a(II)Lfy;→fy.m=biomeName）
        t.biomeWcmM = "a";
        t.biomeAtM = "a";
        t.biomeNameF = "m";
        // 结构缺位 null 群（alpha 无面=UNSUPPORTED 14 键随锚 capabilities 实钉）
        t.getWorldInfoM = null;
        t.rainStrF = null;
        t.thunderStrF = null;
        t.wiSetRainM = null;
        t.wiSetThunderM = null;
        t.gameTypeF = null;
        t.sleepInBedM = null;
        t.wakeUpM = null;
        t.capSleep = Boolean.FALSE;
        t.sleepOkF = null;
        t.hudPlayerF = null;
        t.hudFontF = null;
        t.hudSettingsF = null;
        t.hudDebugGateF = null;
        t.hudXyzPaint = Boolean.FALSE;
        t.invSizeM = null;
        t.invGetM = null;
        t.invSetM = null;
        t.teBurnF = null;
        t.teCookF = null;
        t.xpF = null;
        t.xpLevelF = null;
        t.playerLevelF = null;
        t.scoreF = null;
        t.xpCooldownF = null;
        t.addXpM = null;
        t.increaseLevelM = null;
        t.xpOrbClassG = null;
        t.addEffectM = null;
        t.removeEffectM = null;
        t.clearEffectsM = null;
        t.effectsMapF = null;
        t.potionClassG = null;
        t.potionEffectClassG = null;
        t.foodStatsM = null;
        t.foodStatsClassG = null;
        t.capXp = Boolean.FALSE;
        t.capEffect = Boolean.FALSE;
        t.capHunger = Boolean.FALSE;
        t.capWeather = Boolean.FALSE;
        t.capGamemode = Boolean.FALSE;
        t.saveNullArgOk = null; // 未取证（禁假绿）
        t.playerF = null;
        t.entityTypeM = null;
        t.light6M = null;
        t.observersF = null;
        t.scatterClassG = null;
        t.idCrops = null;
        t.idSapling = null;
        t.cropsRipeMeta = null;
        // mob 表（⚠️ mob=fb concrete 在册——beta 带 mob:null 断代反向）
        t.mobClasses.put("pig", "on");
        t.mobClasses.put("sheep", "bw");
        t.mobClasses.put("creeper", "dp");
        t.mobClasses.put("skeleton", "dg");
        t.mobClasses.put("zombie", "nr");
        t.mobClasses.put("spider", "be");
        t.mobClasses.put("tnt", "kq");
        t.mobClasses.put("giant", "io");
        t.mobClasses.put("mob", "fb");
        return t;
    }

    /** a1.2.3_01/_02/_04 派生——同映射三构建（草稿互查 62 键全同，TinyAnchor
     *  批跑实证），覆写 id/sha 两键（derive 家族配方）。 */
    private static VersionTable derive123(String versionId, String jarSha1) {
        VersionTable t = build123();
        t.versionId = versionId;
        t.jarSha1 = jarSha1;
        return t;
    }

    /** a1.2.5 内建表——build123 三 delta（entityClassG lu→lv/pig on→oo/
     *  zombie nr→ns+IProgress ps→pt 随 saveWorldDesc）；钩组独立 TARGETS_125
     *  （HUD nj→nk）。锚库=a1.2.5.json。 */
    private static VersionTable build125() {
        VersionTable t = build123();
        t.versionId = "a1.2.5";
        t.blockClassG = "np";
        t.jarSha1 = "f48c7b6442ad8d01099ecee1c7c7332f1b1a80da"; // 实算对榫
        t.entityClassG = "lv";
        t.saveWorldDesc = "(Lpt;)V";
        t.mobClasses.put("pig", "oo");
        t.mobClasses.put("zombie", "ns");
        return t;
    }

    /** a1.1.0-1 内建表——Alpha a1.1 子带（L-18 2026-11-28，TinyAnchor 直建）。
     *  值源=锚库 a1.1.0-1.json（PASS=57 零 MISS；specA11 回灌 a1.1.2_01 校准
     *  逐槽全等=产线自证）。a1.1 结构面：World=cn 直读（无 WorldInfo——time c/
     *  seed u/spawn o-p-q/difficulty l）；Entity=kh pos ak-ar 群+healthF=E+
     *  iframesF=aW；IProgress nu→**nt**（a1.1.0 断代，a1.1.2 回 nu）；
     *  entityListM=i（a1.2=k 断代）；LOAD_WORLD=两参形 a(Lcn;String;)V ENTRY
     *  （a1.2 起三参断代反向）；mob=ek concrete 在册；getbiome UNSUPPORTED
     *  （biomeNameF 未钉随 a1.1.2_01 件表形态）。saveNullArgOk=null 禁假绿。 */
    private static VersionTable build110() {
        VersionTable t = new VersionTable();
        t.versionId = "a1.1.0-1";
        t.family = "G3"; // 扁平散件+未混淆主类（G3-alpha，a1.1.2_01 同族）
        t.blockClassG = "ly"; // Block 类（v1.1.0/v1.1.1 tiny 同字母）
        t.jarSha1 = "ea8db151ce4d1b2d4c60beb6ebc0abb65e8d7444"; // 实算对榫

        // World 写读面（cn）
        t.setBlockM = "d";
        t.getBlockM = "a";
        t.getMetaM = "e";
        t.setMetaSilentM = "b"; // setBlockMetadataWithNotify (IIII)V
        t.getLightM = "j";
        t.teGetM = "b";
        t.playSoundM = "a";
        t.spawnEntityM = "a";
        t.setEntityDeadM = "d";
        t.entityListM = "i";   // ⚠️ a1.2=k 断代
        t.explodeM = "a";
        t.saveWorldM = "a";    // a(Lnt;)V public 包装（IProgress nt，1.1.2 回 nu）
        t.saveWorldDesc = "(Lnt;)V";
        t.difficultyF = "l";
        t.playerListF = "k";
        // World 直读面（无 WorldInfo——宿主=World）
        t.worldTimeF = "c";
        t.randSeedF = "u";
        t.spawnXF = "o";
        t.spawnYF = "p";
        t.spawnZF = "q";
        // Entity 定位面（kh）
        t.entityClassG = "kh";
        t.setPosRotM = "b";
        t.setPosRotDesc = "(DDDFF)V";
        t.posXF = "ak";
        t.posYF = "al";
        t.posZF = "am";
        t.motXF = "an";
        t.motYF = "ao";
        t.motZF = "ap";
        t.yawF = "aq";
        t.pitchF = "ar";
        t.healthF = "E";
        t.iframesF = "aW";
        // 物品栏面（EP=dm/InventoryPlayer=ev/ItemStack=fp 随 tiny）
        t.invF = "b";
        t.invMainF = "a";
        t.invArmorF = "b";
        t.invCurF = "d";
        t.isCountF = "a";
        t.isIdF = "c";
        t.isDmgF = "d";
        t.addStackM = "a";     // addItemStackToInventory(Lev/fp;)Z
        t.itemClassG = "di";
        t.itemsF = "c";
        t.itemEntityG = "dx";
        t.entityListClassG = "ew";
        t.entityListLookupM = "b";
        // 结构缺位 null 群（随 a1.1.2_01 件表形态：biome 名未钉+TE/XP/效果/饥饿/
        // gamemode/sleep/hud 字段面 alpha 缺位）
        t.getWorldInfoM = null;
        t.rainStrF = null;
        t.thunderStrF = null;
        t.wiSetRainM = null;
        t.wiSetThunderM = null;
        t.gameTypeF = null;
        t.biomeWcmM = null;
        t.biomeAtM = null;
        t.biomeNameF = null;
        t.sleepInBedM = null;
        t.wakeUpM = null;
        t.capSleep = Boolean.FALSE;
        t.sleepOkF = null;
        t.hudPlayerF = null;
        t.hudFontF = null;
        t.hudSettingsF = null;
        t.hudDebugGateF = null;
        t.hudXyzPaint = Boolean.FALSE;
        t.invSizeM = null;
        t.invGetM = null;
        t.invSetM = null;
        t.teBurnF = null;
        t.teCookF = null;
        t.xpF = null;
        t.xpLevelF = null;
        t.playerLevelF = null;
        t.scoreF = null;
        t.xpCooldownF = null;
        t.addXpM = null;
        t.increaseLevelM = null;
        t.xpOrbClassG = null;
        t.addEffectM = null;
        t.removeEffectM = null;
        t.clearEffectsM = null;
        t.effectsMapF = null;
        t.potionClassG = null;
        t.potionEffectClassG = null;
        t.foodStatsM = null;
        t.foodStatsClassG = null;
        t.capXp = Boolean.FALSE;
        t.capEffect = Boolean.FALSE;
        t.capHunger = Boolean.FALSE;
        t.capWeather = Boolean.FALSE;
        t.capGamemode = Boolean.FALSE;
        t.saveNullArgOk = null; // 未取证（禁假绿）
        t.playerF = null;
        t.entityTypeM = null;
        t.light6M = null;
        t.observersF = null;
        t.scatterClassG = null;
        t.idCrops = null;
        t.idSapling = null;
        t.cropsRipeMeta = null;
        // mob 表（mob=ek concrete 在册）
        t.mobClasses.put("pig", "mu");
        t.mobClasses.put("sheep", "bo");
        t.mobClasses.put("creeper", "dd");
        t.mobClasses.put("skeleton", "cw");
        t.mobClasses.put("zombie", "mb");
        t.mobClasses.put("spider", "ax");
        t.mobClasses.put("tnt", "jd");
        t.mobClasses.put("giant", "hl");
        t.mobClasses.put("mob", "ek");
        return t;
    }

    /** a1.1.0-2 派生——与 a1.1.0-1 互查 58 键全等=同映射两构建（derive 配方）。 */
    private static VersionTable derive1102() {
        VersionTable t = build110();
        t.versionId = "a1.1.0-2";
        t.jarSha1 = "66e8319d9b34662cdaf985ec3c1e0e926fcad46e"; // 实算对榫
        return t;
    }

    /** a1.1.2 内建表——build110 两 delta（IProgress nt→nu 回 1121 形+pig mu→mv）；
     *  钩组=与 a1.1.2_01 JSON 件 hooks 五钩六元组全等，经表 hookSpecs 承接
     *  （L-65 四刀起 GROUPS.TARGETS_1121 退役，a1.1.2 表本体留待 alpha 刀，账本 §68）。
     *  锚库=a1.1.2.json（tiny=v1.1.1，mca-anchor 档案件=运行时不装载）。 */
    private static VersionTable build112() {
        VersionTable t = build110();
        t.versionId = "a1.1.2";
        t.jarSha1 = "f9b4b66f9c18bf4800d80f1c8865a837f92c6105"; // 实算对榫
        t.saveWorldDesc = "(Lnu;)V";
        t.mobClasses.put("pig", "mv");
        // 钩五元组=a1.1.2_01 件 hooks 同值（L-18 全同形判决；nu 形回 1121）
        t.hookSpecs.put("SAVE_WORLD", "cn|a|(Lnu;)V|1|1|ENTRY");
        t.hookSpecs.put("WORLD_CTOR", "cn|<init>|(Ljava/io/File;Ljava/lang/String;)V|1|1|ENTRY");
        t.hookSpecs.put("LOAD_WORLD", "net/minecraft/client/Minecraft|a|(Lcn;Ljava/lang/String;)V|1|1|ENTRY");
        t.hookSpecs.put("RUN_TICK", "net/minecraft/client/Minecraft|i|()V|1|1|ENTRY");
        t.hookSpecs.put("HUD_RENDER", "lu|a|(FZII)V|1|1|EXIT");
        return t;
    }
}
