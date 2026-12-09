# 指纹锚库（fingerprints）

机器可读的版本目标锚库：把 verscan 手工调研批钉好的逐版字节码指纹（`<repo>/docs/compatibility/verscan/*.md`）与 0327 基线表（`<repo>/java/agent/src/com/mcworldagent/agent/WorldOps.java` 常量区 + `HookTargets.java`）转成 JSON，供 B1 对账与 B2（tiny 对账 / F1 锚库回归夹具）消费。本批=纯数据转换，零新算法、不改任何现有代码。

## 文件清单（9 件，每版一个 `<versionId>.json`）

c0.30-c ｜ in-20100223 ｜ inf-20100327（基线） ｜ inf-20100618 ｜ inf-20100629 ｜ a1.1.2_01 ｜ a1.2.6 ｜ b1.7.3 ｜ b1.8.1

## Schema

```
versionId      版本 id（与 verscan 文件名一致）
jarSha1        jar SHA1（主卷 §0 对榫表实算钉死；查不到=null 并在 provenance 注明）
jarState       三态：original | high-fidelity | none（本批 9 件全部 original，主卷 §0 逐行核对）
family         混淆世代：G1=Classic 半可读 com.mojang.* ｜ G2=包路径混淆 net.minecraft.* ｜ G3=扁平散件（0629 起）
targets        { 语义槽位名: { class, name, descriptor } }
capabilities   { op名: OK | fingerprint-unconfirmed | capability-absent | not-implemented }
provenance     { 槽位名: 判据来源一句话（javap/verscan§/WorldOps 行号/案卷§） }
confidence     { 槽位名: confirmed | candidate }
tinyDiff       预留（B2 tiny 对账用，本批一律 null）
```

## 槽位（targets key）命名约定

- 用 WorldOps 语义名：`worldClass / setBlock / getBlockId / saveWorld / worldTime / randSeed / spawnX|Y|Z / playerField / entityList / itemEntityClass / setEntityDead / playSound / teGet / invField / invMain / invArmor / invCur / addStack / isCount / isId / isDmg / itemClass / itemRegistry / setPosRot / posX|Y|Z / motX|Y|Z / yaw / pitch / health / iframes / entityType / getMeta / setMetaSilent / light6 / getLight / observers / difficulty / scatterClass / teBurn / teCook / invSize / invGet / invSet / explode / spawnEntity / worldCtor / runTick / guiIngame / chunkGenHeight / mobPig…mobBase` 等。
- `class` 一律点分 FQCN（内部名把 `.` 换 `/` 即得）；G3 扁平类无包时直接写字母类名（如 `ez`）。
- 字段槽的 `descriptor` = 字段描述符（`I/J/F/D/[L…;/L…;`）；方法槽 = 方法描述符；纯类槽 `name=null、descriptor=null`。
- **0327 件与 WorldOps.java 常量逐字段一致**（B1 自洽验收基准）：方法/字段槽 `name` = 对应常量值，类槽 `class` = 对应 G_* 常量值。注：A1 迁移批后 WorldOps 常量=VersionRegistry 表值的别名；**L-65 起 `inf-20100327.json` 已改写为运行时 schema（`mca-runtime-v1`，ops/mobs/hooks 全谱，本目录旧 targets-schema 件由 git 历史归档）**，权威值以该件为准（删码前逐字段等值校验 0 diff 在案，账本 §65）。
- **L-65 二刀起 `inf-20100618.json` 同法改写为运行时 schema**（`mca-runtime-v1`，ops 34+hooks 4 六元组，旧 targets/capabilities/confidence 三件套锚件由 git 历史归档），权威值以该件为准（删码前逐字段等值校验 0 diff 在案，账本 §66）。
- **L-65 三刀起 `inf-20100629.json` 同法改写为运行时 schema**（`mca-runtime-v1`，ops 42+mobs 10+hooks 4 六元组，旧三件套锚件由 git 历史归档），权威值以该件为准（删码前逐字段等值校验 0 diff 在案，账本 §67）。
- **L-65 四刀起 `a1.1.2_01.json` 同法改写为运行时 schema**（`mca-runtime-v1`，ops 47+mobs 9+hooks 5 六元组，旧三件套锚件由 git 历史归档；a1.1.2 硬编码表钩组同值经 `build112()` hookSpecs 承接），权威值以该件为准（删码前逐字段等值校验 0 diff 在案，账本 §68）。
- **L-65 五刀起 `a1.2.0.json`/`b1.2_02.json` 同法改写为运行时 schema**（`mca-runtime-v1`，ops 50/49+mobs 9+hooks 5 六元组，旧三件套锚件由 git 历史归档；两态别名腿 a1.2.0=43ffc4de、b1.2_02=093f371e 随刀迁 VersionRegistry 静态块 JSON 装载后补挂），权威值以该件为准（删码前逐字段等值校验 0 diff 在案，账本 §71）。
- **L-65 六刀起 `b1.7.3.json`/`b1.7.json`/`b1.7_01.json`/`b1.7.2.json` 同法改写为运行时 schema**（`mca-runtime-v1`，四件各 ops 70+mobs 9+hooks 4 六元组，旧 mca-anchor/mca-fingerprint 档案件由 git 历史归档；derive17 单源派生面随刀退役=派生件全谱自载，仅 versionId/jarSha1 两键差异），权威值以该件为准（删码前逐字段等值校验 0 diff 在案，账本 §72）。
- **L-65 七刀起 `b1.8.1.json`/`b1.8.json`/`b1.8-pre2.json` 同法改写为运行时 schema**（`mca-runtime-v1`，三件各 ops 96+mobs 8+hooks 4 六元组，旧 mca-fingerprint-v1 草稿/档案件由 git 历史归档；build181/derive18 单源派生面随刀退役=派生件全谱自载，仅 versionId/jarSha1 两键差异），权威值以该件为准（删码前逐字段等值校验 0 diff 在案，账本 §73）。
- **L-65 八刀起 `b1.9-pre1.json`/`b1.9-pre2.json`/`b1.9-pre3-1350.json`/`b1.9-pre3-1402.json`/`b1.9-pre5.json`/`b1.9-pre6.json`/`1.0.0-rc1.json`/`1.0.0-rc2-1633.json`/`1.0.0-rc2-1649.json`/`1.0.0-rc2-1656.json` 同法改写为运行时 schema**（`mca-runtime-v1`，十件各 ops 100~112+mobs 8/9+hooks 4 六元组，旧 mca-fingerprint-v1 草稿/档案件由 git 历史归档；derive19pre3_1350/derive100rc2_1649/1656 单源派生面随刀退役=十件各自全谱），权威值以该件为准（删码前逐字段等值校验 0 diff 在案，账本 §74）。
- **L-65 九刀起 `b1.5_01.json`/`b1.4_01.json` 同法改写为运行时 schema**（`mca-runtime-v1`，两件各 ops 69/62+mobs 9/8+hooks 4 六元组，旧 mca-fingerprint-v1 档案件由 git 历史归档；b1.4_01 件 giant 键缺席=判决③未到世，MOB_CLASSES.get null→bad-kind Rejected 响亮面与退役 null 值同形），权威值以该件为准（删码前逐字段等值校验 0 diff 在案，账本 §75）。
- **L-65 十刀起 `b1.6.json`/`b1.6.1.json`/`b1.6.2.json`/`b1.6.3.json`/`b1.6.4.json`/`b1.6.5.json`/`b1.6.6.json` 同法改写为运行时 schema**（`mca-runtime-v1`，七件各 ops 69+mobs 9+hooks 4 六元组，旧 mca-fingerprint-v1 草稿锚件由 git 历史归档；build16 基准件+derive16 单源派生面随刀退役=七件各自全谱，1.6.1-4 零断代继承仅 versionId/jarSha1 两键差异、1.6.5-6 断代采纳 pos aM-aO/mot aP-aR+healthF Y+look aS/aT；ops 69=旧草稿 67 非 null 槽+blockClassG/hudXyzPaint 两槽补入谱，9 null 槽=键缺席协议），权威值以该件为准（删码前逐字段等值校验 0 diff 在案，账本 §76）。
- **L-65 十一刀起 `a1.2.3.json`/`a1.2.3_01.json`/`a1.2.3_02.json`/`a1.2.3_04.json`/`a1.2.5.json`/`a1.1.0-1.json`/`a1.1.0-2.json`/`a1.1.2.json` 同法改写为运行时 schema**（`mca-runtime-v1`，a1.2 子带五件各 ops 57+a1.1 子带三件各 ops 54，均 mobs 9+hooks 5 六元组（含 WORLD_CTOR），旧 mca-fingerprint-v1 草稿锚件由 git 历史归档；build123/derive123/build125/build110/derive1102/build112 六法+TARGETS_123/TARGETS_125/TARGETS_110 三钩组+GROUPS 七腿随刀退役=八件各自全谱，a1.2.3 系四件同映射互查 62 键全等、a1.1.0 两件互查全等=派生仅 versionId/jarSha1 两键差异；a1.1.2 钩组=与 a1.1.2_01 件同值五钩入件 hooks 段（GROUPS 本无腿，四刀表 hookSpecs 先例）；alpha 结构缺位 14 op UNSUPPORTED/caps 六面 FALSE/mob=fb·ek concrete 在册判决=各件 provenance，权威值以该件为准，删码前逐字段等值校验 0 diff 在案，账本 §77）。
- **L-65 十二刀起 `b1.8-pre1-1.json`/`b1.8-pre1-2.json` 同法改写为运行时 schema**（`mca-runtime-v1`，两件各 ops 98+mobs 8+hooks 4 六元组，旧 mca-anchor 草稿锚件由 git 历史归档；build18pre1/derive18pre1_2 两法+TARGETS_18pre1 钩组+GROUPS 最后两腿随刀退役=两件各自全谱，单映射两构建=派生件仅 versionId/jarSha1 两键差异；独立映射带 ru/nx/abi 禁复用 181 组+四断代 ki/bx/D/e+XP 右移 aT/aU/aV/au/aC+saveNullArgOk=TRUE+EntityCreature 抽象 mob 槽不登记判决=各件 provenance）。**本刀起本目录=登记表与钩组唯一数据源**（VersionRegistry 零硬编码表、HookTargets GROUPS 零腿，账本 §78）。
- **gap265 收口批 `a1.2.6.json` 旧 L-17 B5 锚（targets/capabilities/confidence 三件套）改写为运行时 schema**（`mca-runtime-v1`，ops 62+mobs 9+hooks 5，TinyAnchor specA12 实 jar PASS=59+LOAD_WORLD/WORLD_CTOR/HUD/mobs 手工腿 javap 实锤，旧锚证据链全文存 verscan a1.2.6.md，账本二卷 §96）；同批入表四缺口件 `a1.1.1.json`/`inf-20100616-1808.json`/`inf-20100617-1531.json`/`b1.3-1733.json`（逐槽实 jar 证据非借表）；VersionRegistry 静态块补 a1.0.4 封装别名腿 c4a1074d（betacraft 件=官方件 375/375 class 逐字节全等）。本目录现 135 件=133 runtime+2 旧 schema（c0.30-c/in-20100223，Classic/Indev 段留案）。
- **Indev 战役批1（账本 §108，2026-12-09）`in-20100223.json` 旧 targets schema 档改写为运行时 schema**（`mca-runtime-v1`，ops 77+mobs 8+hooks 5 六元组含 GEN_SEED 新白名单键；本 jar javap 独立终判非借表，三翻案=entityMapClassG/emGridF/observersF/getLightM/randSeedF 不钉+EntityItem (World,FFF,ItemStack)+pos/mot 全 float 档；status=fingerprint=批2 活体窗未跑）。本目录现 135 件=134 runtime+1 旧 schema（c0.30-c，Classic 段留案）。
- **Indev 战役批2（账本 §109，2026-12-09）`in-20100223.json` 主活体窗 t0223p3 全绿转正 `status=live`**（ops 79=+give 面 itemClassG/itemsF 补钉；GEN_SEED desc 正字 Lnet/minecraft/a/a/g; 全名——窗1 活体网住台架自等腿盲区；op_probe 40+ 腿+e 平表定谳+缺 tag 五键 load 耐受定谳+GEN_SEED id 对榫+seed 冒充禁令活验）。
- **Indev 战役批3（账本 §110，2026-12-09）十三件静态入表**：Band I 原始 `in-20100206-2103`/`in-20100207-1101`/`in-20100207-1703`（World `a.a.f` 形制 ops 72：getBlock c/teGet k/player w/worldTime J 无回绕/health U/inv M）+Band II 原始 `in-20100212-1210`/`in-20100212-1622`/`in-20100213`/`in-20100214`（World `a.a.g` 形制 ops 72：getBlock a/getMeta e/health V/单 40 槽无 armor 数组）+Band III 原始 `in-20100218-0016`（armor 独立数组首入带 ops 73）/`in-20100219`（TE 断代件 ops 79：furnace `a.a.b.a.b` e/f/h/g+chest 对调 `a.a.b.a.c`/Block x/GuiIngame `c.m`）+高仿四件 `in-20100206-2034`（母本 2103，箭雷 NoSuchMethodError 标注）/`in-20100207-1647`（母本 1703）/`in-20100211-2327`（母本 1210，物品收缩+本地落名 in-20100211.jar 别名）/`in-20100218-0011`（母本 0016）——逐件 SHA1 本地实算对榫+本 jar javap 独立终判（禁借表；同带兄弟件=目标类清单 diff 零表槽差实证），全件 `status=fingerprint`（批3 用户判决=静态入表，活体窗后移）。本目录现 148 件=147 runtime+1 旧 schema（c0.30-c）。
- verscan 详表未钉出 name+descriptor 的槽位**不收录**（宁缺毋滥，收录=已钉）。

## capabilities 判据（35 op 清单 = CommandChannel.java KNOWN_OPS）

- `inf-20100327`：35 op 全 `OK`（实跑全绿 35 op，phase1 案卷）。
- 其余 8 版：详表明确钉出入口指纹面 → `OK`；详表明确断代/确认不存在（如 Classic 无 TileEntity/无 meta/无 NBT）→ `capability-absent`；详表标 ⚠️ 待细验/❓/仅注册表级证据 → `fingerprint-unconfirmed`；详表未覆盖的 op 面一律 `fingerprint-unconfirmed`。**不许猜**。
- `listops` 例外：agent 自省面零游戏调用，不依赖指纹，九版一律 `OK`。
- `not-implemented` 本批不启用，预留（agent 侧未实现的 op）。

## confidence

`confirmed` = 详表/实跑钉死且无歧义；`candidate` = 详表钉出但标注签名漂移/语义待复核（如 0629 saveWorld `a(Z)Z`、Alpha HUD `a(FZII)V`、0223 库存 b 数组含义未钉）。

## 脱敏纪律

文档与 JSON 内不写本机绝对路径；仓库内引用一律 `<repo>/…`，jar 位置沿用 verscan 的 `%APPDATA%` 相对写法或 `<workspace>` 占位。
