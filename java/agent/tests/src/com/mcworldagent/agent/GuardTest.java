// [GUARD 2026-11-25] headless guard batch; run via java/agent/tests/run.ps1
package com.mcworldagent.agent;

import java.io.File;
import java.io.FileInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * 守卫批（2026-11-25 自主窗口①）：把"产线宽容"关进笼子。
 * A. FingerprintLoader strict 入口=标记件坏必抛；生产 loadAll 宽容语义不变。
 * B. 19 JSON 闸：registry/fingerprints 全量盘点（件数/宽松 JSON 合法性/
 *    标记分布=2/标记件 buildOrThrow 全过/非标记件必拒 schema）。
 * C. buildOrThrow 负例十四连（unknown slot、sha 形态、钩六元组、mode 白名单…）。
 * D. MiniJson 边界断言：MAX_STRING=256（解码后）、深度≤2、整数子集、
 *    null/数组/浮点/重复键/尾随/控制符/转义/4096 顶限/Long 溢出。
 * E. 信封 fuzz：CommandChannel.validate 拒绝面（协议版本/id 形态/op 已知/
 *    args 形态/targetGeneration）+ 真实 JSON 端到端。
 * F. KNOWN_OPS ↔ LISTOPS 自表面一致性（防"同步维护"注释失守）。
 * args[0]=registry/fingerprints 目录（必填，不存在=FAIL）。
 */
public final class GuardTest {

    private static int checks = 0;
    private static int fails = 0;

    private static void eq(String what, Object expected, Object actual) {
        checks++;
        boolean ok = expected == null ? actual == null : expected.equals(actual);
        if (!ok) {
            fails++;
            System.out.println("FAIL " + what + " expected=" + expected + " actual=" + actual);
        }
    }

    private static void ok(String what, boolean cond) {
        checks++;
        if (!cond) {
            fails++;
            System.out.println("FAIL " + what);
        }
    }

    /** cond 必须抛异常才算过（负例断言）。 */
    private static void throwsEx(String what, Runnable r) {
        checks++;
        try {
            r.run();
            fails++;
            System.out.println("FAIL " + what + " (no throw)");
        } catch (RuntimeException expected) {
            // pass
        }
    }

    public static void main(String[] args) throws Exception {
        File fpDir = args.length > 0 ? new File(args[0]) : null;
        ok("fingerprints dir exists", fpDir != null && fpDir.isDirectory());
        if (fpDir == null || !fpDir.isDirectory()) {
            System.out.println("GuardTest ABORT: no fingerprints dir arg");
            System.exit(1);
        }

        // ---------- A. strict 装载入口 ----------
        List<VersionTable> strict = FingerprintLoader.loadAllStrict();
        eq("strict size", Integer.valueOf(190), Integer.valueOf(strict.size()));
        Set<String> ids = new HashSet<String>();
        for (VersionTable t : strict) {
            ids.add(t.versionId);
        }
        eq("strict ids", "[1.0.0-rc1, 1.0.0-rc2-1633, 1.0.0-rc2-1649, 1.0.0-rc2-1656, a1.0.1, a1.0.10, a1.0.11, a1.0.12, a1.0.13, a1.0.13_01-1, a1.0.13_01-2, a1.0.14-1, a1.0.14-2, a1.0.15, a1.0.16, a1.0.16_01, a1.0.16_02, a1.0.17, a1.0.17_01, a1.0.17_02, a1.0.17_03, a1.0.17_04, a1.0.1_01, a1.0.2, a1.0.2_01, a1.0.2_02, a1.0.3, a1.0.4, a1.0.5, a1.0.5-2133, a1.0.5_01, a1.0.6, a1.0.6_01, a1.0.6_02, a1.0.6_03, a1.0.7, a1.0.8, a1.0.8_01, a1.0.9, a1.1.0-1, a1.1.0-101840, a1.1.0-2, a1.1.1, a1.1.2, a1.1.2_01, a1.2.0, a1.2.0_01, a1.2.0_02, a1.2.1, a1.2.1_01, a1.2.2-1, a1.2.2-1617, a1.2.2-2, a1.2.3, a1.2.3_01, a1.2.3_02, a1.2.3_04, a1.2.3_05, a1.2.4_01, a1.2.5, a1.2.6, b1.0, b1.0.2, b1.0_01, b1.1-1, b1.1-2, b1.1_01, b1.1_02, b1.2, b1.2_01, b1.2_02, b1.3-1, b1.3-1733, b1.3-2, b1.3_01, b1.4-1, b1.4-2, b1.4_01, b1.5, b1.5_01, b1.6, b1.6.1, b1.6.2, b1.6.3, b1.6.4, b1.6.5, b1.6.6, b1.7, b1.7.2, b1.7.3, b1.7_01, b1.8, b1.8-pre1-1, b1.8-pre1-2, b1.8-pre2, b1.8.1, b1.9-pre1, b1.9-pre2, b1.9-pre3-1350, b1.9-pre3-1402, b1.9-pre5, b1.9-pre6, in-20091223-0040, in-20091223-1459, in-20091231-2033, in-20091231-2147, in-20091231-2255, in-20100104-2154, in-20100104-2258, in-20100106-2158, in-20100106-2220, in-20100107-1851, in-20100107-1947, in-20100107-2010, in-20100109-1939, in-20100109-2003, in-20100110, in-20100111-2207, in-20100111-2210, in-20100112-0826, in-20100113-2015, in-20100114, in-20100122-2251, in-20100124-2119, in-20100124-2310, in-20100125, in-20100128-2200, in-20100128-2304, in-20100129-1447, in-20100129-1452, in-20100129-2332, in-20100130, in-20100131-2156, in-20100131-2229, in-20100131-2236, in-20100131-2241, in-20100131-2244, in-20100201-0025, in-20100201-2227, in-20100202, in-20100204-1541, in-20100204-2027, in-20100205-1558, in-20100205-2241, in-20100206-1437, in-20100206-2034, in-20100206-2103, in-20100207-1101, in-20100207-1647, in-20100207-1703, in-20100211-2327, in-20100212-1210, in-20100212-1622, in-20100213, in-20100214, in-20100218-0011, in-20100218-0016, in-20100219, in-20100223, inf-20100227, inf-20100227-1414, inf-20100313, inf-20100316, inf-20100320, inf-20100321, inf-20100325, inf-20100325-1545, inf-20100327, inf-20100330, inf-20100330-1203, inf-20100413, inf-20100414, inf-20100415, inf-20100420, inf-20100607, inf-20100608, inf-20100611, inf-20100615, inf-20100616-1808, inf-20100616-2210, inf-20100617-1531, inf-20100617-2, inf-20100618, inf-20100624, inf-20100625-1, inf-20100625-2, inf-20100627, inf-20100629, inf-20100630-1, inf-20100630-2]", String.valueOf(new TreeSet<String>(ids)));
        // strict 与宽容路径同果（无静默差异）
        List<VersionTable> lenient = FingerprintLoader.loadAll();
        eq("lenient size", Integer.valueOf(190), Integer.valueOf(lenient.size()));

        // ---------- B. 35 JSON 闸（扩版首波 +3 锚：b1.5_01/b1.9-pre2/b1.3_01；V-1 批 +1 锚：b1.4_01；V-6 批 +1 锚：b1.6；全覆盖批产 +6 锚：b1.6.1-1.6.6 SlotVerify 草稿；b1.7 带批 +3 锚：b1.7/b1.7_01/b1.7.2 SlotVerify v2.1 草稿；b1.8 带批 +1 锚：b1.8-pre2 SlotVerify v2.1 草稿——b1.8.json 系替换旧 F6 转写 draft 件数不变；b1.9-pre 带批 +4 锚：b1.9-pre1/b1.9-pre3-1402/b1.9-pre3-1350/b1.9-pre5 TinyAnchor 直建+SlotVerify 继承终账；b1.9-pre6 无 tiny 直建批 +1 锚：b1.9-pre6（pre5 锚+实 jar 结构匹配，整体重映射留案翻正）；b1.8-pre1 取证批 +2 锚：b1.8-pre1-1/b1.8-pre1-2 TinyAnchor 直建终账=L-14 留案翻正；Alpha a1.2 子带批 +5 锚：a1.2.3/a1.2.3_01/a1.2.3_02/a1.2.3_04/a1.2.5 TinyAnchor 直建终账；Alpha a1.1 子带批 +3 锚：a1.1.0-1/a1.1.0-2/a1.1.2 TinyAnchor 直建终账；RC 带批 +4 锚：1.0.0-rc1/1.0.0-rc2-1633/1.0.0-rc2-1649/1.0.0-rc2-1656 TinyAnchor 直建终账+同映射派生，pre6 锚本批 iframesF 翻案补钉件数不变；L-34 A档entity批 +4 锚：inf-20100316/0320/0321/0325 javap 逐槽实体面终账；L-65 0327 数据化=覆盖既有件为 mca-runtime-v1（件数不变、标记 29→30）；L-65 二刀 0618 同法=覆盖既有锚件 inf-20100618.json（件数不变、标记 30→31）；L-65 三刀 0629 同法=覆盖既有锚件 inf-20100629.json（件数不变、标记 31→32）；L-65 四刀 a1.1.2_01 同法=覆盖既有锚件 a1.1.2_01.json（件数不变、标记 32→33）；L-65 五刀 a1.2.0+b1.2_02 同法=覆盖既有锚件 a1.2.0.json/b1.2_02.json（件数不变、标记 33→35，两态别名腿迁静态块 JSON 装载后补挂）；L-65 六刀 b1.7 带四件同法=覆盖既有锚件 b1.7.3.json/b1.7.json/b1.7_01.json/b1.7.2.json（件数不变、标记 35→39，derive17 派生面随刀退役=四件各自全谱）；L-65 七刀 b1.8 带三件同法=覆盖既有锚件 b1.8.1.json/b1.8.json/b1.8-pre2.json（件数不变、标记 39→42，build181/derive18 派生面随刀退役=三件各自全谱）；L-65 八刀 b1.9-pre 系+RC 带十件同法=覆盖既有锚件 b1.9-pre1/b1.9-pre2/b1.9-pre3-1350/b1.9-pre3-1402/b1.9-pre5/b1.9-pre6.json+1.0.0-rc1/1.0.0-rc2-1633/1.0.0-rc2-1649/1.0.0-rc2-1656.json（件数不变、标记 42→52，derive19pre3_1350/derive100rc2_1649/1656 派生面随刀退役=十件各自全谱）；L-65 九刀 b1.5_01+b1.4_01 两件同法=覆盖既有锚件 b1.5_01.json/b1.4_01.json（件数不变、标记 52→54）；L-65 十刀 b1.6 家族七件同法=覆盖既有锚件 b1.6.json/b1.6.1-1.6.6.json（件数不变、标记 54→61，derive16 派生面随刀退役=七件各自全谱）；L-65 十一刀 Alpha 系八件同法=覆盖既有锚件 a1.2.3.json/a1.2.3_01.json/a1.2.3_02.json/a1.2.3_04.json/a1.2.5.json/a1.1.0-1.json/a1.1.0-2.json/a1.1.2.json（件数不变、标记 61→69，build123/derive123/build125/build110/derive1102/build112 六法+TARGETS_123/125/110 三钩组+GROUPS 七腿随刀退役=八件各自全谱 57/54 ops+9 mobs+5 hooks）；L-65 十二刀 b1.8-pre1 两件同法=覆盖既有锚件 b1.8-pre1-1.json/b1.8-pre1-2.json（件数不变、标记 69→71，build18pre1/derive18pre1_2 两法+TARGETS_18pre1 钩组+GROUPS 最后两腿随刀退役=两件各自全谱 98 ops+8 mobs+4 hooks，**本刀起 VersionRegistry 零硬编码表+HookTargets GROUPS 零腿=登记与钩组全谱 JSON 唯一路**；L-65 缺口取证批（账本 §79）+10 件：b1.0 手工全谱钉（无 tiny 件，dd/mm 字母独立表）+b1.1-1/b1.1-2/b1.2 TinyAnchor 直建（retromcp b1.1/b1.2 client.tiny，PASS=58 净+giant/biomeNameF/WORLD_CTOR 三手工腿）+b1.3-1/b1.3-2 直建（b1.3-pcg tiny，PASS=66+八槽 javap 补钉）+b1.4-1/b1.4-2/b1.5 直建（借 b1.4_01/b1.5_01 tiny 同代形制，PASS=69/77 净）+b1.3_01 v1 草稿转正 runtime（strict 71→81、json 75→84、草稿件 4→3）；L-65 缺口取证二波（账本 §80）+5 件：b1.0_01/b1.0.2=b1.0 表 SlotVerify 继承复核（classlist 同形 542/542+PASS=55×2，13 MISS 全为代缺槽）+b1.1_01/b1.1_02 TinyAnchor 直建（retromcp b1.1 client.tiny，PASS=58×2）+b1.2_01 TinyAnchor 直建（retromcp b1.2 client.tiny，PASS=58，dn/pe/Minecraft 漂移件实 jar 复核）；五件 giant/biomeNameF/WORLD_CTOR/saveWorld 包装形手工腿逐件重钉全中（strict 81→86、json 84→89、草稿件 3 不变）；L-65 缺口批三波一波 alpha（账本 §81）+7 件：a1.0.2_01/a1.0.2_02/a1.0.5_01/a1.0.6/a1.0.7/a1.0.8_01/a1.0.9 TinyAnchor specA10 直建终账（retromcp 各版 client.tiny+实 jar ASM 核验 PASS=62~68；a1.0.2 带 World 字母对 tiny 漂移=实 jar javap 手工重钉 entityListM/difficultyF/randSeedF/spawnXYZ 五槽+playerListF 结构缺位判决）（strict 86→93、json 89→96、草稿件 3 不变）；L-65 缺口批三波二波 alpha（账本 §82）+14 件：a1.0.10/a1.0.11/a1.0.12/a1.0.13/a1.0.13_01-1/a1.0.13_01-2/a1.0.14-1/a1.0.15/a1.0.16/a1.0.16_01/a1.0.16_02/a1.0.17_02/a1.0.17_03/a1.0.17_04 TinyAnchor specA10 直建终账（retromcp a1.0.10~a1.0.17 client.tiny+实 jar ASM 核验 PASS=64~68；a1.0.16 实 jar World 同形 a1.0.15=retromcp tiny 实为 a1.0.16_01 构建映射（a1.0.2_01 一波先例）=实 jar javap 手工重钉 difficultyF/playerListF/worldTimeF/spawnXYZ/randSeedF 七槽；a1.0.17_02 实 jar World 比 a1.0.17_03 少一 protected int=六槽手工重钉；13_01-x/14-1/16_01/02/17_0x 借带内 tiny 全 PASS）（strict 93→107、json 96→110、草稿件 3 不变）；L-65 缺口批三波三波 alpha（账本 §83）+7 件：a1.2.0_01/a1.2.0_02/a1.2.1_01 TinyAnchor specA12 直建（retromcp a1.2.0-a1.2.1_01 range client.tiny+实 jar ASM 核验 PASS=60×2/59；a1.2.1_01 World cu 布局比 a1.2.0 少一 int=spawn/seed 块整体左移，NBT 字符串锚 javap -c 重钉 spawn m/n/o+randSeed u（草稿 n/o/v=型撞车假绿，a1.0.16 二波先例同形判决））+a1.2.2-1/a1.2.2-2 无 tiny=GenBridge 结构桥自 a1.2.3（a1.2.2 代字母全重生成，classlist 矩阵 onlyA/B=8/3+byteDrift≈443 判决独立代；桥自证=base a1.2.3→target a1.2.5 全表复现在册；Entity pos/mot 左移-1=setPosRot DLOAD/FLOAD 语义腿、iframesF 桥 idx 重钉 bc 被自减语义腿翻案=be、RUN_TICK 桥字母 a 被最大 public void()V 腿翻案=i；mob=EntityList 字符串表桥 9/9 自证+fb 祖先链兜底）+a1.2.3_05/a1.2.4_01 借 a1.2.5 tiny 直建（PASS=59×2，LOAD_WORLD tiny 陈旧 a1.2.0 代形=实 jar 手工腿 a(Lcx;String;Lea;)V 同 a1.2.5 在册形；两件 classlist 同形 symdiff=0/byteDrift=5）；七件 WORLD_CTOR javap public(File,String)V 全中+NBT 锚逐件复核（strict 107→114、json 110→117、草稿件 3 不变）；⑤高仿覆盖批-Infdev 四件（账本 §93）+4 锚：inf-20100227-1414/inf-20100325-1545/inf-20100330-1203/inf-20100616-2210 逐件独立钉（1414/1545=F1 --world-class 手工覆盖+javap 调用点取证：1414 母本 0227 带 mob ctor 剥光/无 time/health 腿=稀疏表，1545 母本 0325 带全 mob；1203 母本 0330 五槽对榫全中；2210 母本 0616 邻带判决=0615 形+pos 右移；1414 本地件=1419 名同构建别名，索引无 1419 行）（strict 114→118、json 117→121、草稿件 3 不变）；⑤高仿覆盖批-Alpha 十件（账本 §94）+10 锚：a1.0.1/a1.0.2/a1.0.5-2133/a1.0.6_02/a1.0.8/a1.0.17/a1.0.17_01/a1.1.0-101840/a1.2.1/a1.2.2-1617 F1 直编（G3 带探针全中，零 --world-class）+五钩 javap access=1 实锤+World public ctor(File,String) 逐件核+邻带真实表对榫母本判决（关键槽+9 mob 字母全等母本带，异相件排除；entityType/iframes 再生字母逐件记 provenance）（strict 118→128、json 121→131、草稿件 3 不变）；gap265 收口补漏批（账本二卷 §96）+5 件：a1.1.1/inf-20100616-1808/inf-20100617-1531/b1.3-1733 四缺口件 TinyAnchor/SlotVerify 逐槽实 jar 证据入表 + a1.2.6 旧 L-17 锚 schema 件转写 mca-runtime-v1（覆盖既有件=旧 schema 3→2、runtime 128→133、json 131→135）；Indev 战役批1（账本 §108，2026-12-09）in-20100223 旧 targets schema 档改写 mca-runtime-v1 全谱（ops 77+mobs 8+hooks 5 六元组含 GEN_SEED 新白名单键；覆盖既有件=旧 schema 2→1、runtime 133→134、json 135 不变；status=fingerprint=批2 活体窗未跑）；Indev 战役批3（账本 §110，2026-12-09）+13 件入表：Band I 原始三件 in-20100206-2103/0207-1101/0207-1703（World a.a.f 形制：getBlock c/teGet k/player w/worldTime J 无回绕/health U/inv M）+Band II 原始四件 in-20100212-1210/0212-1622/0213/0214（World a.a.g 形制：getBlock a/getMeta e/health V/单 40 槽 inv 无 armor 数组）+Band III 原始两件 in-20100218-0016（armor 独立数组首入带）/in-20100219（TE 断代件：furnace a.a.b.a.b+chest 对调 c/GUI c.m/Block x）+高仿四件 in-20100206-2034（母本 2103，箭雷标注）/in-20100207-1647（母本 1703）/in-20100211-2327（母本 1210，物品收缩+本地落名别名）/in-20100218-0011（母本 0016）——逐件 SHA1 本地实算对榫+本 jar javap 独立终判（禁借表，同带兄弟件=目标类清单 diff 零表槽差实证）；全件 status=fingerprint（批3 用户判决=静态入表，活体窗后移=戒律 2.2-7）（strict 134→147、json 135→148、runtime 134→147）；Indev 战役批4a（账本 §114，2026-12-12）+13 件入表：0.31 期原始件 Band A（in-20091223-1459/in-20091231-2255）+Band B（in-20100104-2258/in-20100110）+Band C（in-20100124-2310/0125/0128-2304/0129-1452/0130/0131-2244/0201-0025/0201-2227/0202）——逐件 SHA1 本地实算对榫+本 jar javap -p/-c 独立终审（MD5 分组证无同形捷径，禁借表）；关键判决：Band C 无公开 nibble 写面=setMetaSilentM 不钉（setmeta 不存在级）、全 jar 无 RandomSeed/Time/Difficulty 键=randSeedF/worldTimeF/difficultyF 全不钉（§106② 维持，F1 randSeed HIGH=CreatedOn 假阳剔除）、health=NBT Health 配对 U(0124-0130)/V(0131+)、0104/0110 runTick=d()V（F1 a()V 改判）、1459/1231 yaw/pitch=w/x（全 jar putfield 扫描实锤）、isDmgF 断代=0131、mobs 泛型 Mob 0124+（0202 具名四 mob 纹理定名）、Band A/B 无存盘/无 TE/无掉落物=稀疏表（20-32 ops）；全件 status=fingerprint（活体窗后移）（strict 147→160、json 148→161、runtime 147→160）；⑤高仿覆盖批-Indev 三十件（账本 §119，2026-12-12）+30 锚：0.31 期索引高仿行全 30 件（in-20091223-0040/02091231-2033/2147/020100104-2154/0106-2158/2220/0107-1851/1947/2010/0109-1939/2003/0111-2207/2210/0112-0826/0113-2015/0114/0122-2251/0124-2119/0128-2200/0129-1447/2332/0131-2156/2229/2236/2241/0204-1541/2027/0205-1558/2241/0206-1437）纯静态批：母本=邻近原始件类级 MD5 全量比对定谳（全 30 件零签名高仿相）；未改类槽=字节同一性直证+差类槽本件 javap 复验（禁借表）；五钩逐件 javap 全中；0122-2251=TE 包掏空差面（teGet/teAdd/chestStack/chestClassG 不钉）；落名别名七件（2147-dev/2158→2159/0826/2015/2251/2200→2203/2332→2333）provenance 注记；闸门普查随批（0112+ 双闸门形、0111- 仅 urlprefix）；全件 status=fingerprint（strict 160→190、json 161→191、runtime 160→190） ----------
        File[] all = fpDir.listFiles();
        List<File> jsons = new ArrayList<File>();
        for (File f : all) {
            if (f.isFile() && f.getName().endsWith(".json")) {
                jsons.add(f);
            }
        }
        eq("json count", Integer.valueOf(191), Integer.valueOf(jsons.size()));
        int marked = 0;
        for (File f : jsons) {
            String text = readUtf8(f);
            ok("lenient-json " + f.getName(), isJson(text));
            boolean isRt = text.indexOf(FingerprintLoader.RUNTIME_SCHEMA) >= 0;
            if (isRt) {
                marked++;
                VersionTable t = FingerprintLoader.buildOrThrow("fingerprints/" + f.getName(), text);
                ok("runtime builds " + f.getName(), t != null);
            } else {
                throwsEx("anchor rejected " + f.getName(),
                        new RunnableBuilder(f, text));
            }
        }
        eq("runtime-marked count", Integer.valueOf(190), Integer.valueOf(marked));

        // ---------- C. buildOrThrow 负例十四连 ----------
        String good = "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\","
                + "\"ops\":{\"setBlockM\":\"c\"}}";
        VersionTable g = FingerprintLoader.buildOrThrow("fingerprints/zz.json", good);
        ok("positive control builds", g != null && "c".equals(g.setBlockM));
        throwsEx("schema mismatch", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-fingerprint-v1\",\"versionId\":\"zz\","
                        + "\"family\":\"G9\",\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\","
                        + "\"ops\":{}}");
            }
        });
        throwsEx("missing versionId", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"family\":\"G9\","
                        + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\",\"ops\":{}}");
            }
        });
        throwsEx("sha not 40-hex", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                        + "\"jarSha1\":\"ABC123\",\"ops\":{}}");
            }
        });
        throwsEx("name != versionId", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/other.json", good);
            }
        });
        throwsEx("ops missing", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                        + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\"}");
            }
        });
        throwsEx("unknown slot", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                        + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\","
                        + "\"ops\":{\"setBlokcM\":\"c\"}}");
            }
        });
        throwsEx("identity slot in ops", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                        + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\","
                        + "\"ops\":{\"versionId\":\"zz\"}}");
            }
        });
        throwsEx("string slot wants string", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                        + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\","
                        + "\"ops\":{\"setBlockM\":5}}");
            }
        });
        throwsEx("int slot wants int", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                        + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\","
                        + "\"ops\":{\"idCrops\":\"5\"}}");
            }
        });
        throwsEx("bool slot wants bool", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                        + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\","
                        + "\"ops\":{\"hudXyzPaint\":\"true\"}}");
            }
        });
        throwsEx("mob wants string", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                        + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\","
                        + "\"ops\":{},\"mobs\":{\"pig\":1}}");
            }
        });
        throwsEx("hook 5-field", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                        + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\","
                        + "\"ops\":{},\"hooks\":{\"world.tick\":\"a|b|V|1|1\"}}");
            }
        });
        throwsEx("hook unknown key", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                        + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\","
                        + "\"ops\":{},\"hooks\":{\"no.such.hook\":\"a|b|(I)V|1|1|enter\"}}");
            }
        });
        throwsEx("hook bad mode", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                        + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\","
                        + "\"ops\":{},\"hooks\":{\"world.tick\":\"a|b|(I)V|1|1|sideways\"}}");
            }
        });
        throwsEx("hook access non-int", new Runnable() {
            public void run() {
                FingerprintLoader.buildOrThrow("fingerprints/zz.json",
                        "{\"schema\":\"mca-runtime-v1\",\"versionId\":\"zz\",\"family\":\"G9\","
                        + "\"jarSha1\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\","
                        + "\"ops\":{},\"hooks\":{\"world.tick\":\"a|b|(I)V|public|1|enter\"}}");
            }
        });

        // ---------- D. MiniJson 边界断言 ----------
        StringBuilder sb256 = new StringBuilder();
        for (int i = 0; i < 256; i++) {
            sb256.append('x');
        }
        Map<String, Object> m256 = MiniJson.parse("{\"k\":\"" + sb256 + "\"}");
        eq("string len 256 ok", Integer.valueOf(256),
                Integer.valueOf(((String) m256.get("k")).length()));
        throwsEx("string len 257 reject", new Runnable() {
            public void run() {
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 257; i++) {
                    b.append('x');
                }
                MiniJson.parse("{\"k\":\"" + b + "\"}");
            }
        });
        // 256 是解码后长度：转义展开同样计入（\\u 展开 1 字符）
        StringBuilder esc = new StringBuilder();
        for (int i = 0; i < 128; i++) {
            esc.append("\\u0041"); // 解码后 128 字符
        }
        for (int i = 128; i < 257; i++) {
            esc.append('y');
        }
        throwsEx("decoded 257 via escapes reject", new Runnable() {
            public void run() {
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 128; i++) {
                    b.append("\\u0041");
                }
                for (int i = 128; i < 257; i++) {
                    b.append('y');
                }
                MiniJson.parse("{\"k\":\"" + b + "\"}");
            }
        });
        ok("escapes decode", "Ay".equals(String.valueOf(
                MiniJson.parse("{\"k\":\"\\u0041y\"}").get("k"))));
        Map<String, Object> nest = MiniJson.parse("{\"a\":{\"b\":1}}");
        ok("depth 2 ok", nest.get("a") instanceof Map);
        throwsEx("depth 3 reject", new Runnable() {
            public void run() {
                MiniJson.parse("{\"a\":{\"b\":{\"c\":1}}}");
            }
        });
        throwsEx("duplicate key reject", new Runnable() {
            public void run() {
                MiniJson.parse("{\"a\":1,\"a\":2}");
            }
        });
        throwsEx("float reject", new Runnable() {
            public void run() {
                MiniJson.parse("{\"a\":1.5}");
            }
        });
        throwsEx("exponent reject", new Runnable() {
            public void run() {
                MiniJson.parse("{\"a\":1e3}");
            }
        });
        throwsEx("array reject", new Runnable() {
            public void run() {
                MiniJson.parse("{\"a\":[1,2]}");
            }
        });
        throwsEx("null reject", new Runnable() {
            public void run() {
                MiniJson.parse("{\"a\":null}");
            }
        });
        throwsEx("trailing reject", new Runnable() {
            public void run() {
                MiniJson.parse("{\"a\":1}x");
            }
        });
        throwsEx("bad escape reject", new Runnable() {
            public void run() {
                MiniJson.parse("{\"a\":\"\\q\"}");
            }
        });
        throwsEx("raw control reject", new Runnable() {
            public void run() {
                MiniJson.parse("{\"a\":\"x\ty\"}");
            }
        });
        throwsEx("oversize 4097 reject", new Runnable() {
            public void run() {
                StringBuilder b = new StringBuilder("{\"k\":\"");
                while (b.length() <= 4096) {
                    b.append('z');
                }
                b.append("\"}");
                MiniJson.parse(b.toString());
            }
        });
        // 顶限内 4096 字符文档必须通过（唯一长键拼装，避开 MAX_STRING/重复键）
        StringBuilder b = new StringBuilder("{\"a\":1");
        int idx = 0;
        while (4095 - b.length() >= 261) { // 条目=","+键+":1"，键 256 → 261
            b.append(",\"").append(padKey(idx++)).append("\":1");
        }
        int finalKey = 4095 - b.length() - 5; // 先算后拼（链式 append 中 length() 会被前缀污染）
        b.append(",\"").append(repeat("m", finalKey)).append("\":1").append('}');
        final String doc4096 = b.toString();
        eq("size 4096 boundary ok", Integer.valueOf(4096), Integer.valueOf(doc4096.length()));
        ok("doc4096 parses", !MiniJson.parse(doc4096).isEmpty());
        throwsEx("long overflow reject", new Runnable() {
            public void run() {
                MiniJson.parse("{\"a\":9223372036854775808}");
            }
        });
        eq("negative number", Long.valueOf(-7),
                MiniJson.parse("{\"a\":-7}").get("a"));
        eq("bool literals", Boolean.TRUE, MiniJson.parse("{\"a\":true}").get("a"));
        eq("false literal", Boolean.FALSE, MiniJson.parse("{\"a\":false}").get("a"));
        throwsEx("top non-object reject", new Runnable() {
            public void run() {
                MiniJson.parse("5");
            }
        });
        throwsEx("empty reject", new Runnable() {
            public void run() {
                MiniJson.parse("");
            }
        });
        ok("empty object ok", MiniJson.parse("{}").isEmpty());

        // ---------- E. 信封 fuzz ----------
        Map<String, Object> env = new HashMap<String, Object>();
        env.put("protocolVersion", Long.valueOf(1));
        env.put("id", "1717000000123-a1b2");
        env.put("op", "place");
        eq("valid envelope pass", null, CommandChannel.validate(env));
        eq("proto missing", "protocolVersion must be integer",
                CommandChannel.validate(sub(env, "protocolVersion", null)));
        eq("proto string", "protocolVersion must be integer",
                CommandChannel.validate(sub(env, "protocolVersion", "1")));
        eq("proto 2", "unsupported protocolVersion 2 (agent speaks 1)",
                CommandChannel.validate(sub(env, "protocolVersion", Long.valueOf(2))));
        eq("proto 0", "unsupported protocolVersion 0 (agent speaks 1)",
                CommandChannel.validate(sub(env, "protocolVersion", Long.valueOf(0))));
        eq("id missing", "id must be string", CommandChannel.validate(sub(env, "id", null)));
        eq("id 65ch", "bad id (charset/length)",
                CommandChannel.validate(sub(env, "id", repeat("i", 65))));
        eq("id dot", "bad id (charset/length)",
                CommandChannel.validate(sub(env, "id", "a.b")));
        eq("id empty", "bad id (charset/length)",
                CommandChannel.validate(sub(env, "id", "")));
        eq("op unknown", "unknown op 'warp'",
                CommandChannel.validate(sub(env, "op", "warp")));
        eq("op non-string", "op must be string",
                CommandChannel.validate(sub(env, "op", Long.valueOf(3))));
        eq("args string", "args must be object",
                CommandChannel.validate(sub(env, "args", "x")));
        eq("args number", "args must be object",
                CommandChannel.validate(sub(env, "args", Long.valueOf(1))));
        eq("tg string", "targetGeneration must be integer",
                CommandChannel.validate(sub(env, "targetGeneration", "2")));
        eq("tg long pass", null,
                CommandChannel.validate(sub(env, "targetGeneration", Long.valueOf(2))));
        eq("id 64ch pass", null, CommandChannel.validate(sub(env, "id", repeat("i", 64))));
        // 真实封包端到端：MiniJson→validate
        Map<String, Object> real = MiniJson.parse(
                "{\"protocolVersion\":1,\"id\":\"1717000000123-a1b2\",\"op\":\"place\","
                + "\"args\":{\"x\":0,\"y\":71,\"z\":0,\"blockId\":4},\"save\":true}");
        eq("real envelope pass", null, CommandChannel.validate(real));
        // 协议违例 JSON 一律 parse 抛（consume 侧落 REJECTED bad-json）
        throwsEx("envelope dup key reject", new Runnable() {
            public void run() {
                MiniJson.parse("{\"protocolVersion\":1,\"protocolVersion\":2,\"id\":\"a\",\"op\":\"save\"}");
            }
        });

        // ---------- F. KNOWN_OPS ↔ LISTOPS 自表面一致 ----------
        // 括号感知切分（';' 出现在 [..] 说明里不算分隔），首条目剥 "ops=" 前缀
        Set<String> fromList = new HashSet<String>();
        List<String> entries = new ArrayList<String>();
        StringBuilder cur = new StringBuilder();
        int depth = 0;
        for (char ch : CommandChannel.LISTOPS.toCharArray()) {
            if (ch == '[') {
                depth++;
            } else if (ch == ']') {
                depth--;
            }
            if (ch == ';' && depth == 0) {
                entries.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        entries.add(cur.toString());
        for (String entry : entries) {
            String e = entry.trim();
            if (e.startsWith("ops=")) {
                e = e.substring(4);
            }
            if (e.isEmpty()) {
                continue;
            }
            int cut = e.indexOf('(');
            int sp = e.indexOf(' ');
            if (cut < 0) {
                cut = sp;
            } else if (sp >= 0 && sp < cut) {
                cut = sp;
            }
            fromList.add(cut < 0 ? e : e.substring(0, cut));
        }
        eq("listops self-surface == KNOWN_OPS",
                String.valueOf(new TreeSet<String>(CommandChannel.KNOWN_OPS)),
                String.valueOf(new TreeSet<String>(fromList)));
        ok("ops count >= 30", CommandChannel.KNOWN_OPS.size() >= 30);

        System.out.println("GuardTest checks=" + checks + " fails=" + fails);
        System.exit(fails == 0 ? 0 : 1);
    }

    /** copy of base map, set/remove one key (null value = remove). */
    private static Map<String, Object> sub(Map<String, Object> base, String k, Object v) {
        Map<String, Object> m = new HashMap<String, Object>(base);
        if (v == null) {
            m.remove(k);
        } else {
            m.put(k, v);
        }
        return m;
    }

    private static String repeat(String s, int n) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n; i++) {
            b.append(s);
        }
        return b.toString();
    }

    /** 256 字符唯一键（数字前缀+k 填充）。 */
    private static String padKey(int i) {
        StringBuilder k = new StringBuilder(String.valueOf(i));
        while (k.length() < 256) {
            k.append('k');
        }
        return k.toString();
    }

    /** anchor 文件负例包装（buildOrThrow 对非 runtime schema 必拒）。 */
    private static final class RunnableBuilder implements Runnable {
        private final File f;
        private final String text;

        RunnableBuilder(File f, String text) {
            this.f = f;
            this.text = text;
        }

        public void run() {
            FingerprintLoader.buildOrThrow("fingerprints/" + f.getName(), text);
        }
    }

    private static String readUtf8(File f) throws Exception {
        FileInputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                b.write(buf, 0, n);
            }
            return new String(b.toByteArray(), "UTF-8");
        } finally {
            in.close();
        }
    }

    // ---------- 宽松 JSON 校验器（全 JSON：null/数组/深嵌套允许，锚库档案合法形态） ----------

    private static boolean isJson(String text) {
        try {
            int[] p = { 0 };
            ws(text, p);
            val(text, p, 0);
            ws(text, p);
            return p[0] == text.length();
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static void ws(String s, int[] p) {
        while (p[0] < s.length() && " \t\n\r".indexOf(s.charAt(p[0])) >= 0) {
            p[0]++;
        }
    }

    private static void val(String s, int[] p, int depth) {
        if (depth > 64) {
            throw new IllegalArgumentException("deep");
        }
        if (p[0] >= s.length()) {
            throw new IllegalArgumentException("eof");
        }
        char c = s.charAt(p[0]);
        if (c == '{') {
            p[0]++;
            ws(s, p);
            if (p[0] < s.length() && s.charAt(p[0]) == '}') {
                p[0]++;
                return;
            }
            while (true) {
                ws(s, p);
                if (p[0] >= s.length() || s.charAt(p[0]) != '"') {
                    throw new IllegalArgumentException("key");
                }
                str(s, p);
                ws(s, p);
                expect(s, p, ':');
                ws(s, p);
                val(s, p, depth + 1);
                ws(s, p);
                if (p[0] >= s.length()) {
                    throw new IllegalArgumentException("eof obj");
                }
                char d = s.charAt(p[0]++);
                if (d == '}') {
                    return;
                }
                if (d != ',') {
                    throw new IllegalArgumentException("comma");
                }
            }
        } else if (c == '[') {
            p[0]++;
            ws(s, p);
            if (p[0] < s.length() && s.charAt(p[0]) == ']') {
                p[0]++;
                return;
            }
            while (true) {
                ws(s, p);
                val(s, p, depth + 1);
                ws(s, p);
                char d = s.charAt(p[0]++);
                if (d == ']') {
                    return;
                }
                if (d != ',') {
                    throw new IllegalArgumentException("arr comma");
                }
            }
        } else if (c == '"') {
            str(s, p);
        } else if (c == 't') {
            lit(s, p, "true");
        } else if (c == 'f') {
            lit(s, p, "false");
        } else if (c == 'n') {
            lit(s, p, "null");
        } else if (c == '-' || (c >= '0' && c <= '9')) {
            num(s, p);
        } else {
            throw new IllegalArgumentException("unexpected " + c);
        }
    }

    private static void expect(String s, int[] p, char c) {
        if (p[0] >= s.length() || s.charAt(p[0]) != c) {
            throw new IllegalArgumentException("want " + c);
        }
        p[0]++;
    }

    private static void lit(String s, int[] p, String l) {
        if (!s.startsWith(l, p[0])) {
            throw new IllegalArgumentException("lit " + l);
        }
        p[0] += l.length();
    }

    private static void num(String s, int[] p) {
        int start = p[0];
        if (s.charAt(p[0]) == '-') {
            p[0]++;
        }
        while (p[0] < s.length() && "0123456789.eE+-".indexOf(s.charAt(p[0])) >= 0) {
            p[0]++;
        }
        if (p[0] == start) {
            throw new IllegalArgumentException("num");
        }
    }

    private static void str(String s, int[] p) {
        expect(s, p, '"');
        while (true) {
            if (p[0] >= s.length()) {
                throw new IllegalArgumentException("unterm");
            }
            char c = s.charAt(p[0]++);
            if (c == '"') {
                return;
            }
            if (c == '\\') {
                char e = s.charAt(p[0]++);
                if (e == 'u') {
                    p[0] += 4;
                }
            }
        }
    }

    private GuardTest() {
    }
}
