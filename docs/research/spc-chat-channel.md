# SPC（SinglePlayerCommand）T 键 Chat 命令通道初步调研

> 日期：2026-12-03（L-48i 批，账入 plan L-48i / 账本 §49 预约销案）
> 对象：`%APPDATA%\.betacraft\versions` 全部 19 件 `-singleplayercommand` mod 件 vs 对应原版 jar 实 diff（索引纪律 §0.11：SPC 件=mod 衍生件，不作版本事实依据；本调研事实对象=mod 件本身）。
> 定位：MCWorldAgent 第五输入面（T 键 Chat=MC 层走 MCWorldAgent 命令通道）的前置调研。取证腿=jar tf 条目 diff + javap -p/-c/-v 常量池 + 可读树对照；纯静态，运行期断言另行标注。

## 0. 件×面总览矩阵

| 件 | SPC 注入类 | 改动原版类数 | 编译指纹(SourceFile) | 命令表 | T 键腿 | 代际 |
|---|---|---|---|---|---|---|
| a1.2.6-spc | `PlayerHelper`(14327B, 默认包) | **2**（bq=EntityPlayerSP、Minecraft） | 可读名 | 19 指令全量 | 拆原版门 | 官方单文件代 |
| b1.0.2-spc | `PlayerHelper`(12813B) | 2 | 同上 | 与 a1.2.6 逐字同 | 同上 | 官方单文件代 |
| b1.2_02-spc | +SPCLocal{Player,World,Configuration}+SPCServerInterface+WorldEditPlugin+内嵌 WorldEdit.jar(468KB) | — | — | — | — | 插件化起点 |
| b1.3_01/b1.4-spc | +SPCPlugin/SPCPluginManager/Settings | — | — | — | — | 插件框架代 |
| b1.7.3-spc | 25 类（+@SPCCommand 注解、spc_path/spc_paint、SPCCheckVersion），PlayerHelper 112607B | **仅 1**（dc=EntityPlayerSP 5285→16470） | 可读名 | 注解驱动 | 原版单人 chat 已在 | 完整插件代 |
| b1.8.1~1.2.5-spc | 同 b1.7.3 套件（1.1 加 SPCBlock） | — | — | — | — | 延续代 |
| in-20100223-spc | `client/g/PlayerHelper`(13960B)+`client/c/GuiChat`(2387B)+`client/CompressedStreamTools` | **21** | **混淆名** | 19 指令全量 | 新增（原版无 chat） | downgrade 移植代 |
| inf-20100227-1419/1433-spc | 同上 + `com/a/a/NBTTag*`×10 回填 + ChatLine/ThreadDownloadImage/ImageBufferDownload | 16 | 混淆名 | 19 指令全量 | 新增 | downgrade 移植代 |
| 1433-fix / -fix-hiddengui / -pyramid | 同上 | 16(+1) | 混淆名 | — | — | **用户自写叠加 mod**（非 SPC 谱系，§F） |
| inf-20100625-0922-spc | g/PlayerHelper(13757B)+c/GuiChat(2363B) | 9 | 混淆名 | 19 指令全量 | 新增 | downgrade 移植代 |
| a1.0.1_01-spc | 默认包 PlayerHelper(12967B)+GuiChat(2093B) | 9 | 混淆名 | 19 指令全量 | 新增 | downgrade 移植代 |

## A. 模板面：a1.2.6-spc vs a1.2.6 原版

- 条目 diff 极干净：**新增仅 1 类** `PlayerHelper.class`；**删除仅 3 个 META-INF 签名件**（MANIFEST.MF/MOJANG_C.SF/MOJANG_C.DSA，~78KB 未压缩）；**同名改动仅 2 类**：`client/Minecraft.class`(22544→28129)、`bq.class`(3695→5121)。
- spc<原版体积差由删签名件解释，**未删游戏类**——"官方替换式"实为**最小注入+重打包**。
- `PlayerHelper` 形状：字段 `Minecraft b`、`eb ep`(EntityPlayer)、static `HashMap waypoints`；方法 `processCommand(String)`/`readWaypointsFromNBT`/`writeWaypointsToNBT(File)`/`printCurrentTime`/`getTime`/`helpMessage`/`positionAsString`。
- `bq`(EntityPlayerSP) 注入 `public PlayerHelper ph`，构造器 `new PlayerHelper(this.bx, this)`。
- 无 GuiChat/CommandHandler/mod_* 注入家族（官方段 GuiChat=原版类）；`SPC*` 家族 b1.2_02 起才出现。

## B. 指令面（a1.2.6-spc 权威表，常量池 help 串）

**19 条**：clear, difficulty, goto, heal, health, help, home, item, kill, killall, listwaypoints, music, pos, rem, set, setspawn, spawn, tele, time。
别名：i=item、t=tele、p=pos、s=set、l=listwaypoints、diff=difficulty、h=help。
子命令：`/spawn <chicken|cow|creeper|ghast|pig|pigzombie|sheep|skeleton|slime|spider|zombie>`；`/time set|get|day|night + minute|hour|day`；`/health min|max|infinite`。
**无 /give、/gamemode**——give 面由 `/item <ITEMCODE>` 承担。

## C. T 键输入面（核心链路）

原版 a1.2.6 单人**没有 chat**（两钉）：
1. `EntityPlayerSP.sendChatMessage(String)`=空方法（字节码 `0: return` 实锤）；
2. 可读树 `Minecraft.java:937`：`if(this.isMultiplayerWorld() && Keyboard.getEventKey()==keyBindChat.keyCode) displayGuiScreen(new GuiChat())`——T 键被 isMultiplayerWorld 门挡死。

SPC 三刀（原版 `dr`=GuiChat 未动）：
- **Minecraft**：`new dr` 前 `invokevirtual isMultiplayerWorld + ifeq` 门**删除**→T 键单人也开 chat（原版/SPC 字节码对照实锤；余 javap 差异=重编译噪声）。
- **bq.a(String)**（sendChatMessage）：空桩→整体替换为 `ph.processCommand(msg)`。
- **GuiChat 提交腿**（未改）：keyTyped 键码 28(Enter)→`bq.a(trimmed)`；ESC(1) 关闭；输入=自维护 String（无 GuiTextField，100 字符上限+字符白名单过滤）。

**链路定性**：T 键→LWJGL Keyboard.getEventKey→GuiChat 文本→**进程内 Java 方法调用（非网络包）**→`processCommand` 字符串 equalsIgnoreCase 链分发=**进程内命令总线**型输入面。对 MCWorldAgent=第五输入面参考形制。

## D. downgrade 模板判定（用户假设验证）

- 全部 downgrade 件 PlayerHelper **方法集逐字一致**（含私有 `chatMessageList`、方法顺序），仅类型引用换本版本混淆名（0223/0227 Minecraft=`client.d`、0625=`client.f`、a1.0.1_01=`av`）=**同一源工程逐版本重编译**。
- 挂接模式一致：`ph` 字段+`sendChatMessage→processCommand`（a1.0.1_01 `df`、1433 `client/g/a` 同形）。
- **编译指纹分代铁证**：官方段改动类 SourceFile=可读名（`EntityPlayerSP.java`）；downgrade 段改动类 SourceFile=**混淆名**（`d.java`/`l.java`），仅 PlayerHelper/GuiChat 保留可读名=移植进"反编译混淆名树"重编译的产物。
- 适配层厚度对比：downgrade 必须自带 GuiChat（旧版无）+回填 NBTTag* 可读名类+CompressedStreamTools+GuiIngame 注入 `addChatMessage`/`chatMessageList`（旧 HUD 无 chat 行）——**改动 9~21 类 vs 官方 2 类**。
- 静态完整性：downgrade PlayerHelper 的类/方法引用在各自 jar 内全部解析成功，**无静态断链**。

## E. 指令缩水判定

downgrade 命令表与 a1.2.6 **逐字节相同**（19 条全量）→"仅 /tele 等少数能用"**非解析器缺失，而是运行期语义断腿**。静态例证：0223 `/spawn` 直 `new EntityZombie(World)` 等（0223 无 EntityList 注册/刷怪/渲染整合=生成实体大概率不 tick/不渲染）；0223 时代无昼夜循环与音乐资源=`/time`、`/music` 后端机制缺失。精确断腿范围需运行时验证（静态只能证"解析器完整+依赖类存在"）。

## F. 0227 变体族（2026-12-03 用户判决修正归属）

- 1419-spc 与 1433-spc 的 SPC 注入类尺寸全等=同一份移植产物套两版。
- **-fix、-fix-hiddengui=用户自写 mod**（SPC 移植之上的叠加件），**非 SPC 谱系，不作调研对象**——原判"修复重建/第三方先例"作废。字节码观察保留为事实：fix 相对 spc 15 类尺寸变化（渲染/GUI 族）；hiddengui 相对 fix 仅 2 处——`client/c/l`（GuiIngame）5535→4919+`char.png` 1360→563，**语义=最小化 MC 原版 F1 功能**（HUD 开关）的实现手段，与 MCA GUI 劫持面无第三方参照关系。
- **-pyramid**（用户确认 2026-12-03：亦为用户自写叠加 mod）：相对基础 spc 仅改 `a/a/f`（2448→3077，含 `a(World)→byte[]` 地形生成器）=levelgen 注入金字塔。

## G. 官方段延续性抽查

- a1.2.6→b1.0.2：同一单文件模式（PlayerHelper 14327→12813，双类改动），命令表逐字同。
- **b1.2_02 架构突变**：SPCLocal*/SPCServerInterface/WorldEditPlugin+内嵌 WorldEdit.jar=插件化起点；b1.3_01 加 SPCPlugin/SPCPluginManager。
- **b1.7.3 完整插件代**：`@SPCCommand(cmd,help,args,example,multiplayer,alias)` 注解+SPCPluginManager 反射注册+SPCCheckVersion(missingRequired/OptionalClasses 自检)+spc_path/spc_paint 交互插件；只改 1 个原版类（dc=EntityPlayerSP 加 ph/multiplayer/phexists/MCVERSION）——b1.4+ 原版单人 chat 已在，无需拆门。

## H. 历史记录腿根因（2026-12-03 定向追问批，era"看不到"三层判决）

**官方基线（a1.2.6）**：GuiIngame=`nl` 与 SPC 件逐字节等（完全复用）——写腿 `a(String)`（320px 折行+add(0,ChatLine)+>50 裁剪）、渲染腿 `a(FZII)`（循环 i<10、`updateCounter<200||GuiChat 开` 才画、alpha=(1-t/200)²×255 淡出）、tick 腿 `a()`（每 tick 全行 ++）；单人回显原版无（sendChatMessage=空桩）。SPC 输出腿=`Minecraft.u → nl.a(String)` 直调 30+ 处。

**三层根因**：
1. **原版 era 全系通病（Mojang 缺陷）**：GuiIngame 渲染循环画 **null**——ChatLine.message 被 ProGuard 按"从未被读"剥离（0223 ChatLine=90B 仅剩 int a；1433 a/h=120B 同），且无生产者=原版 era 连多人 chat 文字都不显示（可读树 GuiIngame.java:178 null-draw 吻合）。
2. **SPC base 件=显示已修好，tick 断线**：0223/1419/1433-spc 扩回 ChatLine.message+注入 addChatMessage+渲染循环已接（javap -c：checkcast→getfield updateCounter→getfield message→drawString，生产/消费闭合）——**静态应可见**；但移植重编译把 tick `a()V` 改名 `updateTick()` 且全 jar 零调用方 → updateCounter 恒 0 → **永不淡出/永不过期**（屏堆最近 10 条常驻）。era GuiChat 仅 ESC/Enter/Bksp 无上下键历史召回=历史唯一出口为 HUD 列表。**0625-0922/a1.0.1_01-spc tick 未断**（方法名保留，淡出全功能）。
3. ~~真·静态不可见=-fix/-fix-hiddengui~~（2026-12-03 用户判决：**fix/hiddengui 与 SPC 无关，不立案**）。mod 改动事实脚注保留：fix 重建 GuiIngame 时 addChatMessage+updateTick 双删、渲染退回 null-draw、PlayerHelper 调用悬空→NoSuchMethodError、a/h 映射错位；pyramid 未动 c/l。

**判决**：era base 件"历史记录看不到"静态不成立（应可见、缺陷=不消失）；若实测仍不可见=运行期嫌疑另验。§E"少数指令能用"的显示腿根因由此精确化。

## H2. 活体矛盾复核批（2026-12-03，用户实测"1433-spc base 任意消息 HUD 零行"vs H② 静态判可见）

全链六环 javap -c 逐环钉（1433-spc 主件+1419-spc 抽查，同链同判）：

- **根因=环2 设计性吞并**：`processCommand` 入口 `toLowerCase → startsWith("/") → substring(1) → split(" ") → 19 条 equalsIgnoreCase 链`，**无斜杠文本/未知指令链尾静默 return**；常量池零 echo/Unknown/Says 类串=SPC 把 chat 劫持成**纯命令控制台**，非聊天回显设计。用户测"任意输入消息"若不带 `/`，零行是必然。
- **余五环静态全通**：环1 GuiChat Enter(28)→`d.f`(g/a).sendChatMessage→`ph.processCommand`（ph 构造完好、GuiChat.b 靠 displayGuiScreen→setWorldAndResolution 回填、输入白名单含 `/`+空格）；环3 `addChatMessage`→`b.add(0,new ChatLine)`（updateCounter 初值 0、>50 尾裁）；环4 **chat 循环 1388-1482 在 `GameSettings.d:Z` 门外**（true/false 两支汇聚 1385 后无条件可达——L-44 门管标题绘制不拦 chat），循环读字段=写字段=同一 `b`，`<200` 门恒真→恒画；环5 写端 d.t=渲染端 d.t（赋值点唯一 d.class 1301 `new c/l`，无第二实例）；环6 tick 断线复认且比 0223 更彻底——1433 `c/l` tick 方法**整个被删**+原版调用点摘除→**永不淡出**（驻留非看不见）。
- **复测判别**：发 `/pos` 或 `/help`——出字且永不消失=与静态吻合（"看不到"因测的是无斜杠文本）；`/pos` 亦零行=剩余嫌疑为运行期异常被 `Minecraft.run()` try/catch 吞（handler 段 3288-3321 不在 processCommand 异常表内），需活体插桩再进。

## 四断言判决

| 断言（用户给定） | 判决 | 关键证据 |
|---|---|---|
| a1.2.6 起=官方替换式 mod | **证实（措辞修正）** | 非整件替换=最小注入：+1 类、改 2 类、删签名；SourceFile 可读名=作者自有工程编译 |
| a1.2.6 之前=非官方 downgrade 移植 | **证实** | 混淆名源码编译指纹+自带 GuiChat+NBT 回填+适配层 9~21 类，与官方段不同代 |
| downgrade 仅 /tele 等少数指令能用 | **存疑偏证实** | 解析器 19 条全量、无静态断链；断腿在运行期语义（spawn/time/music 后端缺失），精确范围待活体 |
| downgrade 均以 a1.2.6 为模板降级移植 | **证实（强）** | 方法集/命令表/帮助串逐字一致+ph 挂接同形；但=同源工程逐版重编译，非直接改 a1.2.6 二进制 |

## 对 MCWorldAgent 第五输入面的含义

1. **参考形制已钉**：T 键 chat=进程内命令总线（GuiChat 采集→sendChatMessage 替换腿→dispatch），零网络依赖——MCA 自建第五输入面可照此链路，注入面最小形=a1.2.6-spc 的"改 2 类"。
2. **era 段成本已量化**：0227~0325 原版连 chat 都没有（无 GuiChat/HUD chat 行/NBT 族），SPC downgrade 适配层 9~21 类=era 自建 T 键 chat 的真实成本参照（含 GuiIngame 注入 addChatMessage 腿，与既有 GUI 劫持面/每帧压制直接交叠）。
3. ~~hiddengui 变体先例~~（2026-12-03 作废）：-fix/-hiddengui=用户自写叠加 mod（hiddengui=最小化 F1），非第三方 SPC 产物——不产生任何第三方参照结论；MCA GUI 劫持面路线维持独立判决不变。
4. **挂账**：era downgrade 件运行期断腿范围活体验证（哪些指令真能用）=可选后续腿；MCA 自建 T 键 chat 开工设计另批。

## I. SPC 对 MCA 实现的启示批（2026-12-03，用户判决"MCA 实现=echo+命令两者都保留，与 SPC 纯命令控制台不同"后的工程启示，七条）

1. **分发层=薄前端接既有总线，不抄 SPC 平行实现**：SPC `processCommand` 是类内 19 条 equalsIgnoreCase 长链=与游戏逻辑平行的第二套命令实现（help 串写死常量池，改指令须整件重编译）。MCA 已有命令通道 v1/v2（ACCEPTED→终态、游戏线程执行、WorldOps 信封）——第五输入面正确形制=T 键采集→一行解析（`/` 前缀判命令）→直接入既有执行队列，零新分发链。
2. **"两者都保留"自带诊断性**（H2 直接教训）：SPC 静默吞非命令文本，连用户都把"被吞"误判成"链路断"。MCA 默认回显分支=用户态活性探针：任意输入必有 HUD 反馈，链路断环表现为"无反馈"而非"错误反馈"，故障域从语义层压缩到渲染层；未知指令亦应 echo 提示（SPC 常量池零 Unknown 串=反面设计）。
3. **注入形态=状态放自家类+原版方法只 append**：SPC downgrade 两大事故（tick 改名断线、fix 映射错位）皆整类重编译产物。MCA 运行时织人切分=chat 列表/时间戳/回显状态入 agent 自有 `ChatBus` 类（不碰原版 ChatLine——era 原版该字段本就被 ProGuard 剥离）；GuiIngame 仅 `a(F)V` 尾部 append 一处 `invokestatic ChatBus.draw(...)`，原方法体其余零改动=HookSnapshot 字节恒等纪律可守。
4. **淡出计时零 tick 耦合**：SPC updateCounter 挂游戏 tick 腿，改名事故直接断线。MCA ChatBus 用墙钟（currentTimeMillis 差值算 alpha）或 RUN_TICK 钩自增自家计数器——对原版方法名零依赖，era 六版字母漂移碰不到。
5. **真成本增量在 T 键挂点不在 chat 本身**：era 原版无 keyBindChat 亦无 sendChatMessage（a1.2.6 才有双锚）——SPC 适配层 9~21 类大头耗于此。MCA 对应腿= Minecraft 主类键盘事件泵（Keyboard.next() 循环所在方法）新钩（GUI_ACTION 同款注入模式）；VersionTable 新槽清单=键盘泵法/GuiIngame 类字母/fontRenderer 字段（L-44 已钉 n）/GuiScreen 基类形状，六版漂移 provenance 先量后写。
6. **包私有约束会再撞一次**：era 混淆类包私有（SPC 把 GuiChat 塞进 `client/c/` 同包即为此）；MCA agent 类不同 classloader 域，同包定义不通→输入屏全反射操作原版 GuiScreen 形状，或复用 L-47 已验证 Proxy/setAccessible 腿。
7. **输入件简单形制已被证明够用**：SPC 自维护 String（键码 1/28/14 三键+100 字符上限+白名单）era 零故障——不必发明更重输入件；上下键历史召回 SPC 未做（原版 b1.4+ 才有），MCA ChatBus 顺手增量。

**总括**：SPC 证明了链路可行性并标出全部断点位置；MCA 路线（薄前端+状态自有类+最小 append）在形态上即绕开其 90% 移植事故。开工设计仍=另批（挂账不变）。

## J. 26.3 原版命令执行后提示串（2026-12-03 补，只 English 版，MCA OP 命令措辞参照）

**来源**：`E:\4k\github-projects\minecraft-release-1.6+-bug-analysis\minecraft-client\26.3.jar`（release 26.3，world_version=5023，protocol 777，Java 25）——**未混淆**（现代 Mojang 官方映射内置：`net/minecraft/commands/Commands`、`client/gui/screens/ChatScreen`、`client/CommandHistory`、`client/gui/components/ChatComponent` 全可读）；串取自 `assets/minecraft/lang/en_us.json`（546577B，commands/argument 相关键 890 条）。同目录在盘：26.3-snapshot-6/7/8、26.2 系、26.4-snapshot-1~5、1.6→1.20.5 系。

### J.1 MCA op 面映射表（逐字英文串，`%s`=占位）

| MCA op | 26.3 键 | 英文串 |
|---|---|---|
| place/dig | `commands.setblock.success` | Changed the block at %s, %s, %s |
| place/dig 失败 | `commands.setblock.failed` | Could not set the block |
| fill | `commands.fill.success` | Successfully filled %s block(s) |
| fill 零变更 | `commands.fill.failed` | No blocks were filled |
| fill 超限 | `commands.fill.toobig` | Too many blocks in the specified area (maximum %s, but specified %s) |
| tp | `commands.teleport.success.location.single` | Teleported %s to %s, %s, %s |
| tp（多实体） | `commands.teleport.success.location.multiple` | Teleported %s entities to %s, %s, %s |
| tp 非法位 | `commands.teleport.invalidPosition` | Invalid position for teleport |
| give | `commands.give.success.single` | Gave %s %s to %s |
| give 超堆叠 | `commands.give.failed.toomanyitems` | Can't give more than %s of %s |
| clear | `commands.clear.success.single` | Removed %s item(s) from player %s |
| clear 试探 | `commands.clear.test.single` | Found %s matching item(s) on player %s |
| spawn | `commands.summon.success` | Summoned new %s |
| spawn 失败 | `commands.summon.failed` | Unable to summon entity |
| spawn 和平 | `commands.summon.failed.peaceful` | Monsters cannot be summoned in Peaceful difficulty |
| settime | `commands.time.set` | Set the time to %s |
| time 查询 | `commands.time.query` | The time is %s |
| setspawn | `commands.spawnpoint.success.single` | Set spawn point to %s, %s, %s [%s] in %s for %s |
| kill | `commands.kill.success.single` | Killed %s |
| gamemode | `commands.gamemode.success.self` | Set own game mode to %s |
| gamemode(他人) | `commands.gamemode.success.other` | Set %s's game mode to %s |
| getblock/getplayer/sethealth/drop/explode/grow | **原版无对应命令**（health/bone-meal/throw 均非原版指令） | 措辞自定，可仿 J.3 模式 |

### J.2 解析层错误串（argument 族，T 键前端可直接复用）

- `argument.pos.missing.int` = Expected a block position；`argument.pos.outofworld` = That position is out of this world!；`argument.pos.unloaded` = That position is not loaded；`argument.pos.mixed` = Cannot mix world and local coordinates (everything must either use ^ or not)
- `argument.block.id.invalid` = Unknown block type '%s'；`argument.item.id.invalid` = Unknown item '%s'
- `argument.entity.notfound.player` = No player was found；`argument.entity.notfound.entity` = No entity was found；`argument.entity.invalid` = Invalid name or UUID；`argument.entity.toomany` = Only one entity is allowed, but the provided selector allows more than one

### J.3 26.3 反馈体系四模式（设计启示，非串本身）

1. **success/failed 对称**：每写命令成对（setblock.success/failed）——MCA 终态 DONE 消息可照此成对；
2. **test=干跑预览**（clear.test.*）：不执行只报"将影响 N"——对应 MCA NO_CHANGE/预览语义的官方先例；
3. **single/multiple 单复数分键**：目标数决定文案——MCA 广播类 op 可仿；
4. **no_changes 显式零变更态**（fillbiome.no_changes = No biome entries were changed）——与 MCA `NoChange`(NO_CHANGE 终态) 精确同构，措辞可取 "No blocks were changed" 形。

**边界注**：26.3 串面向现代命令体系（selector/组件化），era 段 MCA 反馈只需**措辞模板**不需机制照搬；占位符 `%s` 形制可直接沿用（String.format 兼容）。
