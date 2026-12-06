package com.mcworldagent.agent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 版本登记表（A1 迁移批 + A2 双表）。inf-20100327/inf-20100618/inf-20100629/a1.1.2_01/a1.2.0/b1.2_02/b1.7.3/b1.7/b1.7_01/b1.7.2/b1.8.1/b1.8/b1.8-pre2/b1.9-pre1/b1.9-pre2/b1.9-pre3-1350/b1.9-pre3-1402/b1.9-pre5/b1.9-pre6/1.0.0-rc1/1.0.0-rc2-1633/1.0.0-rc2-1649/1.0.0-rc2-1656/b1.5_01/b1.4_01/b1.6/b1.6.1/b1.6.2/b1.6.3/b1.6.4/b1.6.5/b1.6.6/a1.2.3/a1.2.3_01/a1.2.3_02/a1.2.3_04/a1.2.5/a1.1.0-1/a1.1.0-2/a1.1.2/b1.8-pre1-1/b1.8-pre1-2=L-65 数据化批退役硬编码（L-65 十二刀起本类零硬编码表，登记表=JSON 装载唯一路）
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
 * 继承/1.6.5-6 断代采纳判决=各件 provenance，七件各 69 ops+9 mobs+4 hooks 全谱），
 * Alpha 系八件=十一刀退役（账本 §77，build123/derive123/build125/build110/
 * derive1102/build112 六法+HookTargets TARGETS_123/TARGETS_125/TARGETS_110 三钩组
 * +GROUPS 七腿全转 JSON 承接；a1.1.2 钩组本经表 hookSpecs 承接无 GROUPS 腿=
 * 四刀先例，八件各 57/54 ops+9 mobs+5 hooks 全谱；同映射/断代判决=各件 provenance），
 * b1.8-pre1 两件=十二刀退役（账本 §78，build18pre1/derive18pre1_2 两法
 * +HookTargets TARGETS_18pre1 钩组+GROUPS 两腿全转 JSON 承接；两件各 98 ops+
 * 8 mobs+4 hooks 全谱，单映射两构建=派生件仅 versionId/jarSha1 两键差异；
 * 独立映射带 ru/nx/abi+四断代+saveNullArgOk=TRUE 判决=各件 provenance；
 * tables 数组随本刀整退役）
 * （覆盖旧 mca-anchor/mca-fingerprint-v1 锚件，原件存 git 史），
 * 转写=反射 dump 不手抄，删码前逐字段等值校验 0 diff 在案，账本 §65/§66/§67/§68/§71/§72/§73/§74/§75/§76/§77/§78；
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

    // [L-65 十一刀，账本 §77] Alpha 系八版（a1.2 子带批 L-17 五版+a1.1 子带批
    // L-18 三版）=build123/derive123/build125/build110/derive1102/build112 六方法
    // 八字段随硬编码退役，a1.2.3/a1.2.3_01/a1.2.3_02/a1.2.3_04/a1.2.5+
    // a1.1.0-1/a1.1.0-2/a1.1.2 八件 JSON 承接（各件 57 ops（a1.1 三件 54）+9 mobs
    // +5 hooks 六元组全谱；a1.2.3 系四件同映射（互查 62 键全等）/a1.1.0 两件互查
    // 全等=派生件仅 versionId/jarSha1 两键差异；a1.1.2 钩组=表 hookSpecs 五元组
    // 入件 hooks 段（GROUPS 本无腿，四刀先例）；断代/结构缺位判决原文=各件
    // provenance；对榫=A2Table12FamilyTest/A2Table11FamilyTest 换轨；a1.2.6 老
    // B5 锚保留原样不覆盖判决不变）。

    // [L-65 十二刀，账本 §78] b1.8-pre1 两件（L-16 取证批 TinyAnchor 直建终账锚，
    // L-14 留案翻正）=build18pre1()/derive18pre1_2() 两方法两字段随硬编码退役，
    // b1.8-pre1-1.json/b1.8-pre1-2.json 两件 JSON 承接（各件 98 ops+8 mobs+4 hooks
    // 六元组；独立映射带 ru/nx/abi 四断代+XP 右移+saveNullArgOk=TRUE 判决原文=
    // 各件 provenance；单映射两构建=派生件仅 versionId/jarSha1 两键差异；对榫=
    // A2Table18Pre1FamilyTest 换轨）。**tables 数组随本刀整退役=登记表只剩
    // JSON 装载一路**（硬编码优先防回归腿自此空转保留=未知版行为不变）。

    private static final Map<String, VersionTable> BY_ID = new HashMap<String, VersionTable>();
    private static final Map<String, VersionTable> BY_SHA1 = new HashMap<String, VersionTable>();

    static {
        // [L-65 十二刀，账本 §78] 硬编码表面清零：T_18pre1_1/T_18pre1_2 两腿随
        // build18pre1/derive18pre1_2 退役，tables 数组+登记循环整删=BY_ID/BY_SHA1
        // 全由下方 JSON 装载循环填充（装载序=资源名升序=确定性）。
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
        // [gap265 收口批，账本二卷 §96] a1.0.4 封装别名腿：主表绑官方 manifest 件 e5838277
        // （索引原始行权威），本地 betacraft 件 c4a1074d=同代码异封装（375/375 class 逐字节
        // SHA256 全等+symdiff=0，2026-12-06 实算判决，SlotVerify 双件对照 MISS 集全等=
        // 工具启发腿伪影非件差）——attic 启动通路实拉 betacraft 件，无此腿运行时不可达。
        VersionTable t104 = BY_ID.get("a1.0.4");
        if (t104 != null) {
            BY_SHA1.put("c4a1074d4b82b4409cd58c7f9eab2023740c4488", t104);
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

    /**
     * [L-65 十二刀，账本 §78] b1.8-pre1 两件表 build18pre1()/derive18pre1_2()
     * 随硬编码退役=运行时 JSON b1.8-pre1-1/b1.8-pre1-2 两件（mca-runtime-v1）
     * 承接（删码前反射转写+逐字段等值校验 0 diff 在案；取证原文与断代判决见
     * 各件 provenance+老 mca-anchor 锚件，git 史）。
     */

    /**
     * [L-65 十一刀，账本 §77] Alpha 八版表 build123()/derive123()/build125()/
     * build110()/derive1102()/build112() 六方法随硬编码退役=运行时 JSON
     * a1.2.3/a1.2.3_01/a1.2.3_02/a1.2.3_04/a1.2.5/a1.1.0-1/a1.1.0-2/a1.1.2 八件
     * （mca-runtime-v1）承接（删码前反射转写+逐字段等值校验 0 diff 在案；
     * 取证原文与断代判决见各件 provenance+草稿锚旧档案件 mca-fingerprint-v1，
     * git 史）。
     */
}
