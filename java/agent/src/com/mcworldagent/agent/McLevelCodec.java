package com.mcworldagent.agent;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mcworldagent.storage.NbtReader;
import com.mcworldagent.storage.NbtWriter;

/**
 * [Band 0 外挂 mclevel 批，账本 §129] 0122 前无存盘段（§106①判决：0113/0114 连 NBT
 * 库都没有=关窗即失零持久化）的 agent 侧单文件存/载 codec——**agent 扩展形态，
 * 不得冒充原貌**（§106③纪律：真 0122 UI=游戏内文件列表非 AWT；本件同理=外挂回灌，
 * About.Author="MCAgent" 自证）。
 *
 * schema=0124 案底逐键（§106②用户判决「0124 schema 作底本足够给 0122 前用」；
 * tag 类型=本窗 javap -c in-20100124-2310 net.minecraft.a.a.a save 腿实锤，
 * %TEMP%\mcaut\band0gui\0124\loader_c.txt）：
 *   根 ""（NBT 标准匿名根）→ MinecraftLevel compound，子键序 About/Map/
 *   Environment/Entities/TileEntities（TileEntities=顶层件非 Map 内，字节码 536-577 实锤）。
 *   About: Author=S, Name=S, CreatedOn=J
 *   Map: Width/Length/Height=**S**（i2s 实锤非 int）, Blocks/Data=[B,
 *        Spawn=**List[3×S]**（非 compound，com/a/a/f+com/a/a/h 实锤）,
 *   Environment: CloudColor/SkyColor/FogColor=I, SkyBrightness=**B**(y*100),
 *        CloudHeight/SurroundingGroundHeight/SurroundingWaterHeight=**S**,
 *        SurroundingGroundType/SurroundingWaterType=**B**
 *   Entities: List[{id:S, Pos:List[F×3]}]（0124 件走 entity.c 自写；Band 0 无 NBT
 *        件=agent 手构；[§144] LocalPlayer 一条+mob 条目 {id:"Mob"(agent 自定串，
 *        entityTypeM 不存在级), Pos/Motion:List[F×3], Rotation:[yaw,0],
 *        Health:I([§151] healthF 钉件才写)}）
 *   TileEntities: List[]（Band 0=0122 判决 TE 缺位=恒空表）
 *
 * Band 0 消费面差异（取证=%TEMP%\mcaut\band0gui\0114\world_sig.txt/world_c.txt）：
 *   [§143 翻案] 颜色三键转逐件实值（envSkyColorF/envFogColorF/envCloudColorF）——
 *   本注旧判「CloudColor=o / FogColor=p」系误标作废：消费腿终审 n=Sky(ctor 10079487)、
 *   o=Fog(glFogf 宿主 client.a.e 读 n/o)、p=Cloud(/clouds.png 宿主 client.a.b 读 n/p)，
 *   0110/0104 树 tiny 对照同判决（双白常量下旧形制无行为差，故当时未暴露）；
 *   s:F=1.0f 无消费腿证据（Band 0 无昼夜面）→ SkyBrightness 恒写 100；
 *   [§139 翻案] 边界三键原「水位/地型无对应字段→常量 0」判决作废——Floating 活窗
 *   实证 groundLevel 为负值、写 0 重载必乱边界：SurroundingGroundHeight/WaterHeight/
 *   WaterType 改实值读写（envGroundF/envWaterF/envFluidF 逐件 javap 钉，0104 代仅
 *   envWaterF=j，ground/fluid 缺位=回退常量 0 旧语义）；[§140] CloudHeight 同理改实值
 *   （envCloudF=m 13 件钉，0104 缺位回退 128）；spawn d/e/f=**int**（0124 件 f.i/j/k 同 int
 *   入 SHORT 同腿）；玩家 q=net.minecraft.a.a.c，pos f/g/h=float（Entity 字段面实锤）。
 *
 * 载入回灌配方（0114 控制组判决）：new World(public 无参 ctor，字段全自初) → 钉
 * a/b/c/v/w/d/e/f → j=null（进界腿 world.a()V 尾 `if(j==null) j=new f(a,c,b)` 自造
 * [§144 翻案] EntityMap 件（旧注「光源件」误标作废——真 0114 a.b.f javap allsig
 * 2335-2372 实锤=d:List[] 网格+e:平表+a(c)V add 腿，与 registry worldEntityMapF=j
 * 同槽自洽；行为不变=进界腿必自造该件）+ z heightmap 重建 + x/y 清空重种）→ 调
 * LOAD_WORLD 钩目标法 mc.a(World)V（ENTRY 钩顺路更 capturedWorld；WORLD_GATE_BYPASS
 * 同法=进界闸直穿）→ [§144] mob 回灌（置后：spawnEntity 写需 j 在位）。
 *
 * 读侧缺 tag 耐受=§110⑤a 定谳（0223 原生 load 读 0124 schema 件全绿先例）；本件
 * 自读消费 Map 组+Environment 边界三键+云层高+颜色三键（§139/§143：回灌一律在
 * enterLeg.invoke 之前——进界腿 a()V 不覆写这些 env 字段，0110 树 load() 实证；0104 代
 * a()V 仅在 waterLevel==0 时重算，实值回灌天然绕开），About/Entities 回灌语义留账（spawn 游戏重寻先例
 * §110⑤a=Spawn tag 值被载入重算覆盖，Band 0 回灌钉 d/e/f 后 a()V 不覆写 spawn=
 * 活窗对榫门）。
 */
public final class McLevelCodec {

    private McLevelCodec() {
    }

    /** Band 0 分支门：五槽钉齐才启用（戒律 2.2-11 ops 键 ∈ VersionTable 公开字段集）。 */
    public static boolean active() {
        VersionTable T = VersionRegistry.current();
        return T != null && T.mclevelBlocksF != null && T.mclevelDataF != null
                && T.mclevelWidthF != null && T.mclevelLengthF != null
                && T.mclevelHeightF != null;
    }

    /** 索引件缝（台架重定向=防写 repo user.dir；null=SeedIndex.indexFile() 活体锚）。 */
    static File indexFileForTest;

    private static File indexFile() {
        return indexFileForTest != null ? indexFileForTest : SeedIndex.indexFile();
    }

    /** 活体 World → .mclevel（gzip NBT）。返回落盘绝对路径。 */
    public static String save(Object world, File out) throws Exception {
        if (world == null) {
            throw new IllegalStateException("mclevel save: world not captured");
        }
        VersionTable T = VersionRegistry.current();
        int w = intField(world, T.mclevelWidthF);
        int l = intField(world, T.mclevelLengthF);
        int h = intField(world, T.mclevelHeightF);
        byte[] blocks = (byte[]) byteField(world, T.mclevelBlocksF);
        byte[] data = (byte[]) byteField(world, T.mclevelDataF);
        if (blocks == null || data == null) {
            throw new IllegalStateException("mclevel save: blocks/data null");
        }
        int n = w * l * h;
        if (blocks.length != n || data.length != n) {
            throw new IllegalStateException("mclevel save: array len blocks=" + blocks.length
                    + " data=" + data.length + " != " + w + "*" + l + "*" + h + "=" + n);
        }
        Map<String, Object> about = new LinkedHashMap<String, Object>();
        about.put("Author", "MCAgent");
        about.put("Name", stripExt(out.getName()));
        // [§129 用户判决] CreatedOn 语义不动=外挂时间戳；种子=SeedIndex 同构 §128
        // （键=本时刻，Indev 全系通吃腿；Band 0 无原生 createdOnF 字段宿主在账）。
        final long createdOn = System.currentTimeMillis();
        about.put("CreatedOn", Long.valueOf(createdOn));
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("Width", Short.valueOf((short) w));
        map.put("Length", Short.valueOf((short) l));
        map.put("Height", Short.valueOf((short) h));
        map.put("Blocks", blocks);
        map.put("Data", data);
        ArrayList<Object> spawn = new ArrayList<Object>();
        spawn.add(Short.valueOf((short) intField(world, T.spawnXF)));
        spawn.add(Short.valueOf((short) intField(world, T.spawnYF)));
        spawn.add(Short.valueOf((short) intField(world, T.spawnZF)));
        map.put("Spawn", spawn);
        Map<String, Object> env = new LinkedHashMap<String, Object>();
        // [§143] 颜色三键=实值（逐件钉 envSkyColorF/envFogColorF/envCloudColorF；
        // 消费腿证据见 VersionTable 注）。槽 null（防御位，本批 15 件全钉无落此者）
        // =回退 0114 控制组 ctor 默认常量=旧语义。SkyBrightness 仍恒 100（s 无昼夜面）。
        env.put("CloudColor", Integer.valueOf(T.envCloudColorF == null
                ? 16777215 : intField(world, T.envCloudColorF)));
        env.put("SkyColor", Integer.valueOf(T.envSkyColorF == null
                ? 10079487 : intField(world, T.envSkyColorF)));
        env.put("FogColor", Integer.valueOf(T.envFogColorF == null
                ? 16777215 : intField(world, T.envFogColorF)));
        env.put("SkyBrightness", Byte.valueOf((byte) 100)); // s:F=1.0 无昼夜面=恒写
        // [§140] CloudHeight=实值（envCloudF 逐件钉 m；Floating 代=-16 云层在岛下，
        // 写死 128 重载云层错位）。槽 null（0104 代缺位）=回退 128 旧常量语义。
        env.put("CloudHeight", Short.valueOf((short) (T.envCloudF == null
                ? 128 : intField(world, T.envCloudF))));
        // [§139] 边界三键=实值（short 截断保符号，Floating groundLevel<0 关键；槽
        // null=未钉代回退 0=旧语义）。SurroundingGroundType 无 World 宿主（0223 件
        // =Block.grass.blockID 常量）留账。
        env.put("SurroundingGroundHeight", Short.valueOf((short) envInt(world, T.envGroundF)));
        env.put("SurroundingWaterHeight", Short.valueOf((short) envInt(world, T.envWaterF)));
        env.put("SurroundingGroundType", Byte.valueOf((byte) 0));
        env.put("SurroundingWaterType", Byte.valueOf((byte) envInt(world, T.envFluidF)));
        ArrayList<Object> entities = new ArrayList<Object>();
        Object player = T.playerF == null ? null : objField(world, T.playerF);
        if (player != null) {
            // 0124 件 entity.c 自写形制=id+Pos 三 float（[§144] mob 条目补 Motion/
            // Rotation，LocalPlayer 保持原形制=载入侧本就不回灌玩家位）。
            Map<String, Object> pe = new LinkedHashMap<String, Object>();
            pe.put("id", "LocalPlayer");
            ArrayList<Object> pos = new ArrayList<Object>();
            pos.add(Float.valueOf(floatField(player, T.posXF)));
            pos.add(Float.valueOf(floatField(player, T.posYF)));
            pos.add(Float.valueOf(floatField(player, T.posZF)));
            pe.put("Pos", pos);
            entities.add(pe);
        }
        // [§144] mob 条目（批③）：worldEntityMapF→entityMapEntitiesF 平表遍历
        // （entitylist Indev 分支同腿先例 WorldOps.entityList）+instanceof mobs.mob
        // 过滤（a.a.d=EntityLiving 叶，§142 直证；EntityItem a.a.a.b 直继 Entity
        // 天然排除）。⚠️ [活窗复核翻案 r1 判决] EntityPlayer=a.a.b.a **extends**
        // a.a.d（0110 jar SHA1 对榫 javap 直证）=instanceof 单条件必误写玩家
        // （玩家在平表在案）——补 playerF 同一性排除腿。id="Mob"=agent 自定恒串
        // （entityTypeM 不存在级=非原生名表，r1 判决）。Rotation=[yaw,0]：pitchF
        // 未钉=Band 0 无俯仰语义（r1；0114 Entity.a(FFFFF)V 字节码实锤=第 4 参直写
        // l、第 5 参弃置恒写 m=0），载入侧 setPosRot 传 [yaw,0] 即真形制。槽缺位=
        // 跳过=旧 LocalPlayer-only 形制（零变化）。
        String mobG = T.mobClasses.get("mob");
        if (mobG != null && T.worldEntityMapF != null && T.entityMapEntitiesF != null
                && T.posXF != null && T.motXF != null && T.yawF != null) {
            Object em = objField(world, T.worldEntityMapF);
            Object flat = em == null ? null : objField(em, T.entityMapEntitiesF);
            if (flat instanceof List) {
                Class<?> mobC = Class.forName(mobG, false, world.getClass().getClassLoader());
                for (Object e : (List<?>) flat) {
                    if (e == null || e == player || !mobC.isInstance(e)) {
                        continue; // 玩家同一性排除（EntityPlayer extends EntityLiving 翻案腿）
                    }
                    Map<String, Object> me = new LinkedHashMap<String, Object>();
                    me.put("id", "Mob");
                    ArrayList<Object> mpos = new ArrayList<Object>();
                    mpos.add(Float.valueOf(floatField(e, T.posXF)));
                    mpos.add(Float.valueOf(floatField(e, T.posYF)));
                    mpos.add(Float.valueOf(floatField(e, T.posZF)));
                    me.put("Pos", mpos);
                    ArrayList<Object> mot = new ArrayList<Object>();
                    mot.add(Float.valueOf(floatField(e, T.motXF)));
                    mot.add(Float.valueOf(floatField(e, T.motYF)));
                    mot.add(Float.valueOf(floatField(e, T.motZF)));
                    me.put("Motion", mot);
                    ArrayList<Object> rot = new ArrayList<Object>();
                    rot.add(Float.valueOf(floatField(e, T.yawF)));
                    rot.add(Float.valueOf(0f)); // pitch 缺位面=恒 0（见类注）
                    me.put("Rotation", rot);
                    // [§151] Health 键=钉件才写（0124 原生 EntityLiving 存侧补 Health 同形，
                    // §146②b）；未钉代=键缺位，读侧 ctor 默认耐受旧文件。
                    if (T.healthF != null) {
                        me.put("Health", Integer.valueOf(intField(e, T.healthF)));
                    }
                    entities.add(me);
                }
            }
        }
        Map<String, Object> level = new LinkedHashMap<String, Object>();
        level.put("About", about);
        level.put("Map", map);
        level.put("Environment", env);
        level.put("Entities", entities);
        level.put("TileEntities", new ArrayList<Object>()); // 0124 件顶层件（573 实锤）
        // 0122 判决同源：Band 0 无 TE=恒空表
        Map<String, Object> root = new LinkedHashMap<String, Object>();
        root.put("MinecraftLevel", level);
        File parent = out.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IllegalStateException("cannot create " + parent.getAbsolutePath());
        }
        java.nio.file.Files.write(out.getAbsoluteFile().toPath(), NbtWriter.writeGz("", root));
        // 种子登记腿（§128 同构）：本会话 GEN_SEED 捕获在案才落键；缺捕获=响亮
        // skip（§10.4 禁陈旧冒充）。
        try {
            Long s = MCAHooks.seedFor(world);
            if (s == null) {
                MCAHooks.log("SEED_INDEX_SKIP no-capture key=" + createdOn);
            } else {
                boolean ok = SeedIndex.record(indexFile(), Long.toString(createdOn),
                        T.versionId, s.longValue(), stripExt(out.getName()),
                        w + "x" + l + "x" + h);
                MCAHooks.log("SEED_INDEX_WRITE key=" + createdOn + " seed=" + s + " ok=" + ok);
            }
        } catch (Throwable t) {
            MCAHooks.log("SEED_INDEX_WRITE_ERROR " + t);
        }
        return out.getAbsoluteFile().getAbsolutePath();
    }

    /**
     * .mclevel → 新 World 回灌进界（配方见类注）。enterLeg=mc 的 void a(World)V
     * （LOAD_WORLD 钩目标法，hookSpec 消费）；返回载入文件绝对路径。
     */
    public static String loadAndEnter(Object mc, Method enterLeg, File in) throws Exception {
        Map<String, Object> root = NbtReader.readGz(java.nio.file.Files.readAllBytes(in.toPath()));
        Object lvl = root.get("MinecraftLevel");
        if (!(lvl instanceof Map)) {
            throw new IllegalArgumentException("not a mclevel file (no MinecraftLevel root): "
                    + in.getAbsolutePath());
        }
        Object mapO = ((Map<?, ?>) lvl).get("Map");
        if (!(mapO instanceof Map)) {
            throw new IllegalArgumentException("mclevel has no Map compound: " + in.getAbsolutePath());
        }
        Map<?, ?> m = (Map<?, ?>) mapO;
        int w = num(m.get("Width"));
        int l = num(m.get("Length"));
        int h = num(m.get("Height"));
        Object bo = m.get("Blocks");
        Object da = m.get("Data");
        if (!(bo instanceof byte[]) || !(da instanceof byte[])) {
            throw new IllegalArgumentException("mclevel Blocks/Data not [B: " + in.getAbsolutePath());
        }
        byte[] blocks = (byte[]) bo;
        byte[] data = (byte[]) da;
        int n = w * l * h;
        if (blocks.length != n || data.length != n) {
            throw new IllegalArgumentException("mclevel size mismatch: arrays=" + blocks.length
                    + "/" + data.length + " vs " + n);
        }
        int sx = 0;
        int sy = 0;
        int sz = 0;
        Object sp = m.get("Spawn");
        if (sp instanceof List && ((List<?>) sp).size() == 3) {
            List<?> sl = (List<?>) sp;
            sx = num(sl.get(0));
            sy = num(sl.get(1));
            sz = num(sl.get(2));
        }
        VersionTable T = VersionRegistry.current();
        Class<?> wc = enterLeg.getParameterTypes()[0];
        Object world = wc.getConstructor().newInstance();
        setInt(world, T.mclevelWidthF, w);
        setInt(world, T.mclevelLengthF, l);
        setInt(world, T.mclevelHeightF, h);
        setField(world, T.mclevelBlocksF, blocks);
        setField(world, T.mclevelDataF, data);
        setInt(world, T.spawnXF, sx);
        setInt(world, T.spawnYF, sy);
        setInt(world, T.spawnZF, sz);
        // [§139] Environment 边界三键回灌（enterLeg.invoke 之前；缺键/缺槽=跳过
        // =新 World ctor 默认，0104 代 ground/fluid 缺位天然落此腿）。
        Object envO = ((Map<?, ?>) lvl).get("Environment");
        if (envO instanceof Map) {
            Map<?, ?> eg = (Map<?, ?>) envO;
            setEnv(world, T.envGroundF, eg.get("SurroundingGroundHeight"));
            setEnv(world, T.envWaterF, eg.get("SurroundingWaterHeight"));
            setEnv(world, T.envFluidF, eg.get("SurroundingWaterType"));
            setEnv(world, T.envCloudF, eg.get("CloudHeight")); // [§140]
            // [§143] 颜色三键回灌（tag 值即 World int 色位；缺键/缺槽=跳过=ctor 默认）。
            setEnv(world, T.envSkyColorF, eg.get("SkyColor"));
            setEnv(world, T.envCloudColorF, eg.get("CloudColor"));
            setEnv(world, T.envFogColorF, eg.get("FogColor"));
        }
        // [§129] 种子回绑腿：件内 CreatedOn → SeedIndex 查表（同构 §128 盘载读侧，
        // 键宿主=外挂 NBT 值非 World 字段——Band 0 无字段在案）。
        Object aboutO = ((Map<?, ?>) lvl).get("About");
        Object co = aboutO instanceof Map ? ((Map<?, ?>) aboutO).get("CreatedOn") : null;
        Long indexed = null;
        if (co instanceof Long && ((Long) co).longValue() > 0) {
            try {
                indexed = SeedIndex.lookup(indexFile(), Long.toString(((Long) co).longValue()));
            } catch (Throwable t) {
                MCAHooks.log("SEED_INDEX_LOOKUP_ERROR " + t);
            }
        }
        enterLeg.invoke(mc, world); // 钩 ENTRY 更 capturedWorld + a()V 重建 z/j/x/y
        // [§144] mob 回灌必须置 enterLeg 之后：进界腿尾自造 EntityMap j，spawnEntity
        // 写腿需 j 在位（置前=平表写入陈旧件，重载即失）。
        int reflowed = reflowMobs((Map<?, ?>) lvl, world);
        if (reflowed > 0) {
            MCAHooks.log("MCLEVEL_MOB_REFLOW n=" + reflowed);
        }
        if (indexed != null) {
            MCAHooks.bindLoadedSeed(world, indexed.longValue());
        } else {
            MCAHooks.log("SEED_INDEX_MISS key=" + co);
        }
        return in.getAbsolutePath();
    }

    /**
     * [§144 批③] Entities 段 mob 回灌腿。id="Mob" 条目→mobs.mob ctor(World)V
     * （§142 直证）→setPosRot 自解析（T.setPosRotM 名+五 float 参+void，同
     * findEnterLeg 纪律——WorldOps.invokeSetPosRot 内部惰性缓存赋值在 private
     * resolveEntity，codec 直调有未解析风险=r1 判决自解析；缺位=直写 pos 字段兜底）
     * →Motion 直写→WorldOps.attachAI（§141 Indev spawn 同腿复用）→spawnEntityM
     * 自解析单参 void 实例法 invoke（原生入平表+网格，tick 接管物理/渲染）。
     * 单件形制/反射失败=跳过（era readback 宁缺勿炸会话同纪律）；LocalPlayer 条目
     * =spawn 游戏重寻（§110⑤a 先例）不回灌。写侧同门=未钉代文件内天然无 Mob 条目。
     */
    private static int reflowMobs(Map<?, ?> lvl, Object world) throws Exception {
        Object ents = lvl.get("Entities");
        if (!(ents instanceof List)) {
            return 0;
        }
        VersionTable T = VersionRegistry.current();
        Class<?> wc = world.getClass();
        String mobG = T.mobClasses.get("mob");
        java.lang.reflect.Constructor<?> ctor = null;
        Class<?> mobC = null;
        Method posRot = null;
        Method spawn = null;
        int n = 0;
        for (Object o : (List<?>) ents) {
            if (!(o instanceof Map) || !"Mob".equals(((Map<?, ?>) o).get("id"))) {
                continue;
            }
            if (mobG == null || T.spawnEntityM == null) {
                MCAHooks.log("MCLEVEL_MOB_REFLOW_SKIP no-pin id-entry present");
                return n;
            }
            if (ctor == null) {
                mobC = Class.forName(mobG, false, wc.getClassLoader());
                ctor = mobC.getConstructor(wc);
                posRot = findPosRot(mobC, T.setPosRotM);
                spawn = findSpawn(wc, T.spawnEntityM, mobC);
                if (spawn == null) {
                    throw new IllegalStateException("mclevel load: spawnEntity leg '"
                            + T.spawnEntityM + "' not found on " + wc.getName());
                }
            }
            Map<?, ?> c = (Map<?, ?>) o;
            try {
                Object ent = ctor.newInstance(world);
                float[] pos = floats3(c.get("Pos"));
                // Rotation=二元素表（[yaw,0]），floats3 不适用=单取首元素。
                float yaw = 0f;
                Object rotO = c.get("Rotation");
                if (rotO instanceof List && !((List<?>) rotO).isEmpty()
                        && ((List<?>) rotO).get(0) instanceof Number) {
                    yaw = ((Number) ((List<?>) rotO).get(0)).floatValue();
                }
                float px = pos != null ? pos[0] : 0f;
                float py = pos != null ? pos[1] : 0f;
                float pz = pos != null ? pos[2] : 0f;
                if (posRot != null) {
                    posRot.invoke(ent, Float.valueOf(px), Float.valueOf(py), Float.valueOf(pz),
                            Float.valueOf(yaw), Float.valueOf(0f)); // pitch=0（Band 0 无俯仰面）
                } else if (T.posXF != null) {
                    setFloat(ent, T.posXF, px);
                    setFloat(ent, T.posYF, py);
                    setFloat(ent, T.posZF, pz);
                }
                float[] mot = floats3(c.get("Motion"));
                if (mot != null && T.motXF != null) {
                    setFloat(ent, T.motXF, mot[0]);
                    setFloat(ent, T.motYF, mot[1]);
                    setFloat(ent, T.motZF, mot[2]);
                }
                // [§151] Health 回灌：键缺位/非数值=ctor 默认（旧文件耐受，setEnv 同纪律）。
                if (T.healthF != null && c.get("Health") instanceof Number) {
                    setInt(ent, T.healthF, ((Number) c.get("Health")).intValue());
                }
                WorldOps.attachAI(ent, false);
                spawn.invoke(world, ent);
                n++;
            } catch (Exception ignore) {
                // 单件失败=跳过计数（不炸会话；活窗回显 n 对榫兜底）
            }
        }
        return n;
    }

    /** [§144] setPosRot 自解析：名对榫+五 float 参+void+非 static（继承链上找）。 */
    private static Method findPosRot(Class<?> ec, String name) {
        if (name == null) {
            return null;
        }
        for (Class<?> k = ec; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (!Modifier.isStatic(m.getModifiers()) && m.getReturnType() == void.class
                        && m.getName().equals(name) && pt.length == 5) {
                    boolean allFloat = true;
                    for (Class<?> p : pt) {
                        allFloat = allFloat && p == float.class;
                    }
                    if (allFloat) {
                        m.setAccessible(true);
                        return m;
                    }
                }
            }
        }
        return null;
    }

    /** [§144] spawnEntity 自解析：名对榫+单参（形参容纳 mob 类）+void+非 static。 */
    private static Method findSpawn(Class<?> wc, String name, Class<?> mobC) {
        for (Class<?> k = wc; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (!Modifier.isStatic(m.getModifiers()) && m.getReturnType() == void.class
                        && m.getName().equals(name) && pt.length == 1
                        && pt[0].isAssignableFrom(mobC)) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        return null;
    }

    private static float[] floats3(Object v) {
        if (!(v instanceof List) || ((List<?>) v).size() < 3) {
            return null;
        }
        List<?> l = (List<?>) v;
        float[] r = new float[3];
        for (int i = 0; i < 3; i++) {
            Object x = l.get(i);
            if (!(x instanceof Number)) {
                return null;
            }
            r[i] = ((Number) x).floatValue();
        }
        return r;
    }

    private static void setFloat(Object o, String name, float v) throws Exception {
        lookup(o.getClass(), name).setFloat(o, v);
    }

    /**
     * 进界腿结构发现（Band 0 形制）：mc 类上 void m(W)V，W=非原始非 java. 且声明
     * mclevelBlocksF byte[] 字段——五槽门在=World 判别零假阳（0114 client.d 法面
     * a(e)V 唯一命中；hasWorldShape 的 List 声明型约束不适用=0114 World x/y 声明
     * ArrayList 翻案在案）。
     */
    public static Method findEnterLeg(Class<?> mcCls, String blocksF) {
        for (Class<?> k = mcCls; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers()) || m.getReturnType() != void.class
                        || m.getParameterTypes().length != 1) {
                    continue;
                }
                Class<?> p = m.getParameterTypes()[0];
                if (p.isPrimitive() || p.getName().startsWith("java.")) {
                    continue;
                }
                if (hasByteArray(p, blocksF)) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        return null;
    }

    private static boolean hasByteArray(Class<?> c, String fname) {
        for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
            try {
                Field f = k.getDeclaredField(fname);
                if (f.getType() == byte[].class) {
                    return true;
                }
            } catch (NoSuchFieldException ignore) {
            }
        }
        return false;
    }

    private static int num(Object v) {
        return v instanceof Number ? ((Number) v).intValue() : -1;
    }

    private static String stripExt(String name) {
        int i = name.lastIndexOf('.');
        return i > 0 ? name.substring(0, i) : name;
    }

    private static int intField(Object o, String name) throws Exception {
        Field f = lookup(o.getClass(), name);
        return f.getInt(o);
    }

    /** [§139] 边界槽读：null=未钉代 → 0（=旧常量语义，0104 ground/fluid 落此）。 */
    private static int envInt(Object o, String name) throws Exception {
        return name == null ? 0 : intField(o, name);
    }

    /** [§139] 边界槽回灌：槽 null 或 tag 缺位/非数值=跳过（ctor 默认耐受）。 */
    private static void setEnv(Object o, String name, Object v) throws Exception {
        if (name != null && v instanceof Number) {
            setInt(o, name, ((Number) v).intValue());
        }
    }

    private static float floatField(Object o, String name) throws Exception {
        Field f = lookup(o.getClass(), name);
        return f.getFloat(o);
    }

    private static Object byteField(Object o, String name) throws Exception {
        return lookup(o.getClass(), name).get(o);
    }

    private static Object objField(Object o, String name) throws Exception {
        return lookup(o.getClass(), name).get(o);
    }

    private static void setInt(Object o, String name, int v) throws Exception {
        lookup(o.getClass(), name).setInt(o, v);
    }

    private static void setField(Object o, String name, Object v) throws Exception {
        lookup(o.getClass(), name).set(o, v);
    }

    private static Field lookup(Class<?> c, String name) throws Exception {
        for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
            try {
                Field f = k.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignore) {
            }
        }
        throw new NoSuchFieldException(name + " on " + c.getName());
    }
}
