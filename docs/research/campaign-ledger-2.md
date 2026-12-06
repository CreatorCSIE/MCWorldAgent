# 版本扩展战役总账·二卷（§91 起，续一卷编号）

> 开卷判决（2026-12-06 用户令）：一卷 [campaign-ledger.md](./campaign-ledger.md)（§10-90）冻结不加新账，本卷为续账主卷——「账本 §NN」引用规则不变（§91 起指本卷，§10-90 指一卷）。
> 0618 单版字节码调研本体在 [verscan/inf-20100618.md](../compatibility/verscan/inf-20100618.md)（§1-9）；锚 JSON 权威值见 `java/agent/registry/fingerprints/`。

## §91 L-66 0413/0414 六叶构造器+自然生成链取证批（2026-12-06，用户令「摸清构造器——恢复=恢复游戏主循环生物自然生成」，纯取证零代码）

**件账**：0413 sha1=7b39167f（§18 对榫）/0414 sha1=86dd3b15，各 307 class；实体族构造器面逐字同形（两版同映射维持）。转储=`%TEMP%\mcaut\ctor0413414\{sig,code}-{0413,0414}.txt`（javap -p -s / -c 全量）。

**①七叶构造器面（实 jar 定谳）**：`a.c.a.{a,b,c,d,f}`（Monster 叶 5）+`a.c.b.{b,c}`（Animal 叶 2）**全零构造器**（NMS 剥未引用成员，类因渲染/注册引用存活）；基类全在位=`Monster a.c.a.e (a.a.g)V`/`Animal a.c.b.a (a.a.g)V`/`Living a.c.f`/`Entity a.c.b`（World=**a.a.g**，同 0618 带字母）。

**②叶名定谳（EntityList `a.c.e` static{} 注册串，Class→String 逐对）**：`a.c.a.b`=Spider、`a.c.a.c`=Skeleton、`a.c.a.d`=Creeper、`a.c.a.f`=Zombie、`a.c.a.a`=Giant、**`a.c.b.b`=Sheep、`a.c.b.c`=Pig**（b/c 与直觉反，钉死勿翻）；另 `a.c.f`="Mob"（Living 命名化石，§26 补记②同款）、`a.c.a.e`="Monster"。行为旁证：`a.c.a.d` 体内 `world.a(Entity,String,FF)V`（primed 声）+`world.a(Entity,DDDF)V`（爆炸）=Creeper 实锤。

**③自然生成链全钉（Notch 代码健在，只断在构造器）**：
- **注册**=`client.d.b`（PlayerController 子类）构造器两 SpawnEntry：`j=new a.a.b(100, Monster, [Zombie,Skeleton,Creeper,Spider])`、`k=new a.a.b(50, Animal, [Sheep,Pig])`——**Giant 不在生成表**（仅 EntityList NBT+我方 spawn op）。
- **驱动**=client.d.b tick 腿 `j.a(world)`+`k.a(world)`（invokevirtual a.a.b.a(World)V @19/33）=游戏主循环原生自然生成。
- **a.a.b**（SpawnEntry：`int a`=上限/`Class b`=计数基类/`Class[] c`=生成叶表）：`a(World)`=`world.a(Class)<a` 才试；private 十次循环=随机 ±128 偏移+`world.k(III)` 天空/`world.c(III)==Material.a` 空气判定+六步下探+距离 256 闸。
- **生成腿（=欠账正身）**：`c[nextInt(len)].getConstructor(World.class).newInstance(world)`→checkcast `a.c.f`→setPos→`world.a(Entity)V`；**catch Exception→printStackTrace→return**——叶构造器被剥 ⇒ 每次尝试 NoSuchMethodException 被吞+刷屏=**活体 1560 次实锤根因销案**，自然生成零产出但游戏无恙。
- 同形塌腿附带：`a.c.e.a(NBT,World)` 读盘工厂同走 getConstructor(World)=叶 NBT 载入同灭（era 不原生存 mob，影响面=我方 MCA 回灌件）。

**④机制预置盘点（L-48k 遗产）**：NEW_CTOR 七元组已泛化 mob 叶——`HookTargets.isSevenCtorKey` 七键白名单（GIANT/PIG/SHEEP/SPIDER/SKELETON/CREEPER/ZOMBIE_CTOR）+hookId 分派齐+0313 JSON 六叶在册形制（`类|<init>|(Lnet/minecraft/a/a/f;)V|1|0|NEW_CTOR|父类`）。0413/0414 表侧只差 **World 字母 f→g** 换形。

**⑤判决（本批核心发现，实现批形态定调）**：**六叶原构造器≠super-only**——树证（姊妹仓 src-minecraft-infdev-20100413 六叶 ctor=super+texture+moveSpeed/attackStrength 常量初始化）+0415 原生体 javap 对榫（Spider ctor=`super+putfield a.c.f.W:String+putfield a.c.f.an:F`；Skeleton/Creeper/Pig/Sheep=super+W；Zombie=super+W+an+attackStrength）；**0413/0415 EntityLiving 字母逐字全等**（W=texture、an=moveSpeed，逐字段比对无漂移）=0415 体可直译 0413/0414。super-only 合成体 texture=null→渲染腿塌，**劣于现状**——故实现批=**NEW_CTOR 配方扩展**（七元组尾追加 putfield 常量段：owner|name|desc|const 列表，Transformers 发射面+FingerprintLoader 校验+isSevenCtorKey 白名单随扩）+**六叶配方表**（oracle=0415 `javap -c` 原生体逐指令转写，0413/0414 同字母直挂）——**非纯数据路线，需 Java 批**；台架负腿=注入后叶 getConstructor(World) 反射实例化+putfield 值逐字段对榫 0415。
- 收益面=六类自然生成全复活（敌对 4+被动 2，max 100/50 时代原生闸在位）+叶 NBT 读盘腿复活+1560 刷屏自然销案（被真生成取代）。
- 附带一笔：0413 GIANT_CTOR 在册体=super-only（§18 时点认知），Giant 不在自然生成表=无渲染腿急症，但同配方表就绪后宜一并补 texture（"/mob/zombie.png"）——实现批顺案。

**状态**=取证批落账，实现批（Java 配方扩展+两 JSON 六叶入表+台架+活体窗）待令。
