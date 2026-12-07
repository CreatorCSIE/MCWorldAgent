# 高仿重建件兼容登记表（jar 三态=第三态专项，2026-12-06）

> 戒律 2.1-3：jar 三态=原始/高仿重建/无 jar。**本表 14 件全部=高仿重建**
> （索引备注「有对应jar，但基于其他版本mod过」=维护者总结），是正式覆盖目标
> （非旁路），但行为不保证与原始一致——引用/入表必须带本表三态+母本归属。
> 断代结论仍以原始件+索引备注为准；本表件一律 `status=fingerprint`（未活测）。
> 数据源：账本 §93（Infdev 4）/§94（Alpha 10）；表体=`registry/fingerprints/<id>.json`。

## 1. 总表

| versionId | 本地件名 | jar SHA1 | 母本带 | 母本对榫件 | 钉表 ops/mobs/hooks |
|---|---|---|---|---|---|
| inf-20100227-1414 | inf-20100227-1414.jar（nasko 2026-12-07 重命名回 1414 重传，旧 1419 名件作废） | 954f0f9a…6b03 | Infdev 20100227 | inf-20100227 | 64/4/7 |
| inf-20100325-1545 | inf-20100325-1545.jar | cbf081f0…3c97 | Infdev 20100325 | inf-20100325 | 65/10/13 |
| inf-20100330-1203 | inf-20100330-1203.jar | acac0c8b…70ee | Infdev 20100330 | inf-20100330 | 见 JSON |
| inf-20100616-2210 | inf-20100616-2210.jar | e6480b6f…b7de | Infdev 20100616 邻带 | inf-20100615/0618 判决 | 见 JSON |
| a1.0.1 | a1.0.1.jar | fd259240… | Alpha 1.0.1 | a1.0.1_01 | 56/9/5 |
| a1.0.2 | a1.0.2.jar | e5da3e98… | Alpha 1.0.2 | a1.0.2_01 | 56/9/5 |
| a1.0.5-2133 | a1.0.5-2133.jar | 558d3dcb… | Alpha 1.0.5 | a1.0.5 | 56/9/5 |
| a1.0.6_02 | a1.0.6_02.jar | e17e78ab… | Alpha 1.0.6 | a1.0.6 带三件 | 56/9/5 |
| a1.0.8 | a1.0.8.jar | dc1484b1… | Alpha 1.0.8 | a1.0.8_01 | 56/9/5 |
| a1.0.17 | a1.0.17.jar | 1aca8bb5… | Alpha 1.0.17 | a1.0.17_02 | 56/9/5 |
| a1.0.17_01 | a1.0.17_01.jar | eadd49ad… | Alpha 1.0.17 | a1.0.17_02（独立件独立表） | 56/9/5 |
| a1.1.0-101840 | a1.1.0-101840.jar | 98f80791… | Alpha 1.1.0 | a1.1.0-1/-2 | 56/9/5 |
| a1.2.1 | a1.2.1.jar | 7f2bf1c2… | Alpha 1.2.1 | a1.2.1_01 | 56/9/5 |
| a1.2.2-1617 | a1.2.2-1617.jar | e361402c… | Alpha 1.2.2 | a1.2.2-1/-2 | 56/9/5 |

## 2. 兼容面三态标注（方法缺位/签名异/语义异，逐件）

**共性面（14/14）**：混淆字母逐件实钉（禁借表），entityType 等再生字母差异已在
各件 provenance 记录；全部未活测=能力面判定按指纹表+本表差集。

**Infdev 四件（G2，重建代差面较大）**：
- **1414**：存档层**缺位**（无 NBT 六探针零+`.mclevel` 残留）；worldTime/health
  **缺位**（战斗面缺）；HUD 信息腿**缺位**（仅 `c.l|a|(F)V` 钩形）；mob 叶 ctor
  **剥光**（giant/spider/skeleton/creeper/zombie/sheep/pig 不可生成=NEW_CTOR
  不可挂）；mot **签名异**（D 非母本 F=物理面后移）。
- **1545**：存档层**缺位**（同 1414）；health/战斗面**缺位**；mot **签名异**（D）；
  difficulty **未钉**；giant 无 ctor=与母本同相（非差面）。
- **1203**：五槽对榫全中=母本强同相；存档层在册（File,String ctor）；mob 全家
  ctor 在册；MEDIUM 面（health W:I/observers/scatter）未全核=**留空**；
  difficulty **缺位**；GUI_SCREEN/GUI_ACTION **未取证**。
- **2210**：setEntityDead **MISS 未钉**；health（Y:I MEDIUM 未核）/difficulty
  **留空**；GUI 腿**未取证**；Entity pos 右移 h/i/j=0616 段自有序列（非差面，
  断代腿）。

**Alpha 十件（G3，母本带同相度高）**：
- 关键槽（save/spawn/worldTime/randSeed/pos/mot/yaw/entityList）+9 mob 字母
  **全等母本带真实件表**=同相；五钩 javap access 实锤。
- **再生字母差面**：entityType 全体（t/r/w/z vs 真实 u/D/B/F/G，()String 消费面
  兼容=在册）；a1.2.2-1617 iframes（bh vs 真实 be）。
- **缺位/未取证（一律 absent 不钉）**：difficulty、HUD 信息腿（F3/坐标绘制面）、
  渲染腿、TE-chest/drops 腿；a1.0.8+ cow/chicken F1 HIGH 按带内先例未钉。
- a1.2.1/a1.2.2-1617 LOAD 三参形=与母本带同相（非差面）。

## 3. 使用规则

1. 引用本表 14 件的断代/行为结论时，必须标「高仿重建件，母本=X 带」；
   原始件事实仍以索引+原始件 verscan 为准。
2. 运行时接管可用（表已入 registry），但活体行为未验证——op 面 UNSUPPORTED
   判定含「指纹未确认」因（戒律 2.2-9）。
3. 活体窗开启后逐件转正（status→live），差面复核以本表 §2 为清单。
