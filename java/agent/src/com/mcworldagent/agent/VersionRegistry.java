package com.mcworldagent.agent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 版本登记表（A1 迁移批 + A2 双表）。inf-20100327/inf-20100618/inf-20100629/a1.1.2_01/a1.2.0/b1.2_02/b1.7.3/b1.7/b1.7_01/b1.7.2/b1.8.1/b1.8/b1.8-pre2/b1.9-pre1/b1.9-pre2/b1.9-pre3-1350/b1.9-pre3-1402/b1.9-pre5/b1.9-pre6/1.0.0-rc1/1.0.0-rc2-1633/1.0.0-rc2-1649/1.0.0-rc2-1656/b1.5_01/b1.4_01/b1.6/b1.6.1/b1.6.2/b1.6.3/b1.6.4/b1.6.5/b1.6.6=L-65 数据化批退役硬编码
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
 * +HookTargets 七钩组+GROUPS 十腿全转 JSON 承接）、
 * b1.5_01/b1.4_01 两件=九刀退役（账本 §75，build1501/build1401 两法
 * +HookTargets 两钩组+GROUPS 两腿全转 JSON 承接；1401 giant=null 判决
 * =键缺席面 get null→bad-kind 响亮同形，JSON mobs 八项），
 * b1.6 家族七件=十刀退役（账本 §76，build16/derive16 两法
 * +HookTargets TARGETS_16 钩组+GROUPS 七腿全转 JSON 承接；1.6.1-4 零断代
 * 继承/1.6.5-6 断代采纳判决=各件 provenance，七件各 69 ops+9 mobs+4 hooks 全谱）
 * （覆盖旧 mca-anchor 锚件，原件存 git 史），
 * 转写=反射 dump 不手抄，删码前逐字段等值校验 0 diff 在案，账本 §65/§66/§67/§68/§71/§72/§73/§74/§75/§76；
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

    // [L-65 九刀，账本 §75] b1.5_01/b1.4_01 两版=build1501/build1401 两字段两方法
    // 随硬编码退役，b1.5_01.json/b1.4_01.json 两件 JSON 承接（69 ops+9 mobs+4 hooks /
    // 62 ops+8 mobs+4 hooks；判决原文=各件 provenance；对榫=A2Table1501Test/
    // A2Table1401Test 换轨）。
    // [L-65 十刀，账本 §76] b1.6 家族七版（L-12 转正批+全覆盖批产）=
    // build16()/derive16() 两方法七字段随硬编码退役，b1.6.json+b1.6.{1..6}.json
    // 七件 JSON 承接（各件 69 ops+9 mobs+4 hooks 全谱；1.6.1-1.6.4=derive16
    // 零断代继承=基准件全谱副本仅 versionId/jarSha1 两键差异；1.6.5/1.6.6=
    // 断代采纳（si aD 起整段右移 +1：pos aM-aO/mot aP-aR+healthF Y+look aS/aT，
    // 活体翻案判决原文=各件 provenance）=七件各自全谱；对榫=A2Table16Test/
    // A2Table16FamilyTest 换轨）。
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
        VersionTable[] tables = { T_18pre1_1, T_18pre1_2,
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
     * [L-65 九刀，账本 §75] b1.5_01/b1.4_01 表 build1501()/build1401() 硬编码
     * 退役=运行时 JSON b1.5_01.json/b1.4_01.json（mca-runtime-v1）承接
     * （删码前反射转写+逐字段等值校验 0 diff 在案；取证原文与边界判决
     * 见各件 provenance+详表 verscan/b1.5_01.md、b1.4_01.md）。
     */

    /**
     * [L-65 十刀，账本 §76] b1.6 表 build16()/家族派生 derive16() 硬编码
     * 退役=运行时 JSON b1.6.json+b1.6.{1..6}.json 七件（mca-runtime-v1）承接
     * （删码前反射转写+逐字段等值校验 0 diff 在案；取证原文与断代判决
     * 见各件 provenance+草稿锚旧档案件 mca-fingerprint-v1，git 史）。
     */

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
