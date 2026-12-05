package com.mcworldagent.storage;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * [L-46] B 档外挂 save 落盘 CLI（era 六件；账本 §39）。
 * 用法：java com.mcworldagent.storage.SaveAssemble &lt;worldDir&gt; &lt;export.json&gt; &lt;seed&gt;
 * 输入=agent op=saveexport 的 detail JSON（键形与 ChunkExport 读侧逐键同构）；
 * 输出=0327 格式世界：level.dat + 散件 c.&lt;b36x&gt;.&lt;b36z&gt;.dat（§38 写侧模板，
 * GZIP=DataOutputStream(GZIPOutputStream) 同构=NbtWriter.writeGz，root 名恒 ''）。
 *
 * 模板锤（§38/§39）：
 *   level.dat: root→Data{RandomSeed(J),SpawnX/Y/Z(I),Time(J),SizeOnDisk(J),LastPlayed(J),Player(C)}
 *     ——Player 必写（[L-46 勘误] 0327 读侧缺=进界 Entity.readFromNBT 空 Pos get(0) IOOBE 崩，
 *     §38"可缺"仅写侧成立）；RandomSeed 勿填任意（§38 腿 Perlin 枚举/派生制主种子）
 *     ⇒ seed 必传，缺=响亮拒。
 *   散件: root→Level{xPos(I),zPos(I),LastUpdate(J=worldTime tick),Blocks([B),Data([B),
 *     SkyLight([B),BlockLight([B),HeightMap([B),TileEntities(List)} 零附加键。
 *   0227 件（export 无 data/sky/block/height 键）：只写 xPos/zPos/LastUpdate/Blocks
 *     +Entities/TileEntities 空占位六键（[L-48k] 判决②：0415 键形留位不写值——
 *     EntityMap 属 Indev 遗留非 0316+ 语义，实体值腿整体移交工程二）——
 *     余键省略=0327 读侧 isEmpty/ifnull 兜底再生成（§39 背书），勿写垃圾值。
 *
 * [L-48k] 实体/玩家值腿（账本 §50，判决①③）：export 顶层 entities 数组
 *   （0316+ saveExport 产出）按 floor(x)>>>4/floor(z)>>>4 分桶进对应 chunk 的
 *   Entities（0415 compound 键形：id/Pos(List&lt;Double&gt;)/Motion(List&lt;Double&gt;)/
 *   Rotation(List&lt;Float&gt;)/FallDistance/Fire/Air + living 增量 Health/HurtTime/
 *   DeathTime/AttackTime）；实体所在 chunk 不在导出件=丢弃计数（stdout 报数）。
 *   Data.Player=synthPlayer 13 键形制为底，export 带 playerMotX/Y/Z、playerYaw/
 *   playerPitch、playerHealth 时捕获值覆盖（缺省回退 spawn 合成=旧行为）。
 */
public final class SaveAssemble {

    private SaveAssemble() {
    }

    /** 组装主腿：export 树 → worldDir 落盘，返回散件数。 */
    public static int assemble(File worldDir, Map<String, Object> export, long seed) throws IOException {
        long time = reqLong(export, "time");
        // ---- level.dat（§38 键序） ----
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("RandomSeed", Long.valueOf(seed));
        data.put("SpawnX", Integer.valueOf((int) reqLong(export, "spawnX")));
        data.put("SpawnY", Integer.valueOf((int) reqLong(export, "spawnY")));
        data.put("SpawnZ", Integer.valueOf((int) reqLong(export, "spawnZ")));
        data.put("Time", Long.valueOf(time));
        data.put("SizeOnDisk", Long.valueOf(0L));
        data.put("LastPlayed", Long.valueOf(System.currentTimeMillis()));
        // [L-48k] Player 落点=Data.Player（0415 形，判决①全收）：合成 13 键形制为底，
        // export 带捕获键（saveExport 玩家姿态/生命腿）则覆盖，缺省=旧 spawn 合成行为。
        Map<String, Object> player = synthPlayer((int) reqLong(export, "spawnX"),
                (int) reqLong(export, "spawnY"), (int) reqLong(export, "spawnZ"));
        applyPlayerCapture(player, export);
        data.put("Player", player);
        // [L-48b] 噪声种子扩展段（账本 §39⑩）：export 带 streams/streamOrigin 才写
        // （L-46/47 时代 export 无键=不写，saveimport 静默跳过）。0327 读侧对未知
        // Data 键=跳过不炸；saveimport 读回 MCA 重放 Perlin 流。
        Object streams = export.get("streams");
        Object streamOrigin = export.get("streamOrigin");
        // [L-48g] 玩家坐标段：export 带 playerX/playerY/playerZ（saveExport tp 面，
        // parse 产出 Double/Long）→ Data.MCA.PlayerPos。形态判决=List<Double>
        // [x,y,z]，依据=NbtWriter 源码：无 TAG_Double_Array（NBT 规范仅 byte/int
        // 数组），List<Double>=TAG_List(el=6)——tagOf(Double)=6、list() 首元素
        // 推导元素型、value() 写 i64(doubleToLongBits) 全支持；先例=MCA.Streams
        // List<Long>（el=4）与 synthPlayer.Pos List<Double> 同形制；NbtReader/
        // NbtCodec 对 TAG_List(6) 读回 List<Double>——无需三键退路。
        // 独立于 streams：0227 无 streams 但玩家坐标合法，此时 MCA 段单写本键
        // （+Version 判别键，L-48f 存盘自锁同纪律），不碰既有 Streams 结构。
        Object px = export.get("playerX");
        Object py = export.get("playerY");
        Object pz = export.get("playerZ");
        boolean hasPlayer = px instanceof Number && py instanceof Number && pz instanceof Number;
        if (!hasPlayer && (px != null || py != null || pz != null)) {
            throw new IOException("export playerX/playerY/playerZ malformed");
        }
        if (streams != null || streamOrigin != null || hasPlayer) {
            Map<String, Object> mca = new LinkedHashMap<String, Object>();
            if (streams != null || streamOrigin != null) {
                if (!(streams instanceof List) || !(streamOrigin instanceof String)) {
                    throw new IOException("export streams/streamOrigin malformed");
                }
                List<Object> sl = new ArrayList<Object>();
                for (Object o : (List<?>) streams) {
                    if (!(o instanceof Number)) {
                        throw new IOException("export streams element not a number: " + o);
                    }
                    sl.add(Long.valueOf(((Number) o).longValue()));
                }
                mca.put("Origin", streamOrigin);
                // [L-48f] 代际 ID 独立键（Origin=噪声流来源类名，非代际——GUI ours
                // 判别旧版误比 Origin 恒 false=存盘自锁）。saveExport 顶层恒带 versionId。
                Object vid = export.get("versionId");
                if (vid instanceof String) {
                    mca.put("Version", vid);
                }
                mca.put("Mode", "captured");
                mca.put("Streams", sl);
            } else if (export.get("versionId") instanceof String) {
                // [L-48g] player-only MCA（无 streams）亦带 Version：GUI ours 判别
                // 缺键=foreign 保守预警→自家存盘槽再保存被拒（L-48f 自锁案同型）
                mca.put("Version", export.get("versionId"));
            }
            if (hasPlayer) {
                List<Object> pos = new ArrayList<Object>();
                pos.add(Double.valueOf(((Number) px).doubleValue()));
                pos.add(Double.valueOf(((Number) py).doubleValue()));
                pos.add(Double.valueOf(((Number) pz).doubleValue()));
                mca.put("PlayerPos", pos);
            }
            data.put("MCA", mca);
        }
        Map<String, Object> lvlRoot = new LinkedHashMap<String, Object>();
        lvlRoot.put("Data", data);
        worldDir.mkdirs();
        Files.write(new File(worldDir, "level.dat").toPath(), NbtWriter.writeGz("", lvlRoot));
        // ---- 散件 ----
        Object chunks = export.get("chunks");
        if (!(chunks instanceof List)) {
            throw new IOException("export missing chunks list");
        }
        // [L-48k] 实体分桶（判决②③）：export.entities（0316+ saveExport 产出）
        // 按 floor(x)>>>4/floor(z)>>>4 入 chunk 键（=游戏取块约定，era 六版全
        // 无符号移位）；0227~0313 双轨实体经 §52 E2 saveExport EraEntities.active()
        // 腿同样产出 entities 键。形制不符=响亮拒。
        Map<Long, List<Map<String, Object>>> buckets =
                new LinkedHashMap<Long, List<Map<String, Object>>>();
        int entityTotal = 0;
        Object entities = export.get("entities");
        if (entities != null) {
            if (!(entities instanceof List)) {
                throw new IOException("export entities not a list");
            }
            for (Object eo : (List<?>) entities) {
                Map<String, Object> compound = entityCompound(eo);
                List<?> pos = (List<?>) compound.get("Pos");
                double ex = ((Number) pos.get(0)).doubleValue();
                double ez = ((Number) pos.get(2)).doubleValue();
                // [持久化收口批] 分桶键=游戏取块约定 floor>>>4（era 六版 World/
                // ChunkProviderGenerate 全用无符号移位，负半区游戏真 chunk=2^28+n）；
                // 与 saveExport 环件 packChunk(xPosition) 同域，否则负半区实体永丢。
                long key = chunkKey(((int) Math.floor(ex)) >>> 4,
                        ((int) Math.floor(ez)) >>> 4);
                List<Map<String, Object>> b = buckets.get(Long.valueOf(key));
                if (b == null) {
                    b = new ArrayList<Map<String, Object>>();
                    buckets.put(Long.valueOf(key), b);
                }
                b.add(compound);
                entityTotal++;
            }
        }
        int n = 0;
        int entitiesWritten = 0;
        // [E1] export.tiles 分桶（账本 §52）：0227/0313 saveExport 容器登记表面
        // （ReimplContainers.exportTiles）→chunk TileEntities 0415 键形值腿。形制不符=响亮拒。
        Map<Long, List<Map<String, Object>>> tileBuckets =
                new LinkedHashMap<Long, List<Map<String, Object>>>();
        int tileTotal = 0;
        Object tiles = export.get("tiles");
        if (tiles != null) {
            if (!(tiles instanceof List)) {
                throw new IOException("export tiles not a list");
            }
            for (Object to : (List<?>) tiles) {
                Map<String, Object> compound = tileCompound(to);
                int bx = (int) ((Number) compound.get("x")).intValue();
                int bz = (int) ((Number) compound.get("z")).intValue();
                long key = chunkKey(bx >>> 4, bz >>> 4);
                List<Map<String, Object>> b = tileBuckets.get(Long.valueOf(key));
                if (b == null) {
                    b = new ArrayList<Map<String, Object>>();
                    tileBuckets.put(Long.valueOf(key), b);
                }
                b.add(compound);
                tileTotal++;
            }
        }
        int tilesWritten = 0;
        for (Object o : (List<?>) chunks) {
            @SuppressWarnings("unchecked")
            Map<String, Object> c = (Map<String, Object>) o;
            int x = (int) reqLong(c, "x");
            int z = (int) reqLong(c, "z");
            Map<String, Object> level = new LinkedHashMap<String, Object>();
            level.put("xPos", Integer.valueOf(x));
            level.put("zPos", Integer.valueOf(z));
            level.put("LastUpdate", Long.valueOf(time));
            level.put("Blocks", decodeRleBytes(reqStr(c, "blocks"), ChunkExport.BLOCKS_LEN));
            boolean full = c.get("data") != null;
            if (full) {
                level.put("Data", decodeRleNibbles(reqStr(c, "data"), ChunkExport.BLOCKS_LEN));
                level.put("SkyLight", decodeRleNibbles(reqStr(c, "skyLight"), ChunkExport.BLOCKS_LEN));
                level.put("BlockLight", decodeRleNibbles(reqStr(c, "blockLight"), ChunkExport.BLOCKS_LEN));
                level.put("HeightMap", decodeByteArray(reqList(c, "heightMap"), 256));
            }
            // [L-48k] 0415 键形占位（判决②）：两件形制（0227 非 full 四键件与
            // full 件）一律写 Entities+TileEntities——无值=空 List，键位恒在；
            // 带值=0316+ entities 分桶命中件。
            List<Map<String, Object>> bucket = buckets.get(Long.valueOf(chunkKey(x, z)));
            if (bucket != null) {
                entitiesWritten += bucket.size();
            }
            level.put("Entities", bucket == null
                    ? new ArrayList<Object>() : new ArrayList<Object>(bucket));
            List<Map<String, Object>> tbucket = tileBuckets.get(Long.valueOf(chunkKey(x, z)));
            if (tbucket != null) {
                tilesWritten += tbucket.size();
            }
            level.put("TileEntities", tbucket == null
                    ? new ArrayList<Object>() : new ArrayList<Object>(tbucket));
            File f = ChunkExport.chunkFile(worldDir, x, z);
            f.getParentFile().mkdirs();
            Map<String, Object> root = new LinkedHashMap<String, Object>();
            root.put("Level", level);
            Files.write(f.toPath(), NbtWriter.writeGz("", root));
            n++;
        }
        int dropped = entityTotal - entitiesWritten;
        if (dropped > 0) {
            System.out.println("entities dropped (chunk not exported): " + dropped);
        }
        int tilesDropped = tileTotal - tilesWritten;
        if (tilesDropped > 0) {
            System.out.println("tiles dropped (chunk not exported): " + tilesDropped);
        }
        return n;
    }

    /** [E1] export.tiles 元素→0415 chunk TileEntities compound（账本 §52，键形
     *  取证=案卷 era-save-entity-player-forensics §1.5：基类 id String + x/y/z
     *  Integer；Chest=Items List<Compound{Slot Byte,id/Count/Damage}>；Furnace=
     *  同 Items+BurnTime/CookTime Short）。export 侧形制见 ReimplContainers.exportTiles。 */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> tileCompound(Object o) throws IOException {
        if (!(o instanceof Map)) {
            throw new IOException("export tiles element not an object: " + o);
        }
        Map<String, Object> t = (Map<String, Object>) o;
        String kind = reqStr(t, "kind");
        if (!"Chest".equals(kind) && !"Furnace".equals(kind)) {
            throw new IOException("export tiles bad kind: " + kind);
        }
        Map<String, Object> c = new LinkedHashMap<String, Object>();
        c.put("id", kind);
        c.put("x", Integer.valueOf((int) reqNum(t, "x")));
        c.put("y", Integer.valueOf((int) reqNum(t, "y")));
        c.put("z", Integer.valueOf((int) reqNum(t, "z")));
        List<Object> items = new ArrayList<Object>();
        Object slots = t.get("slots");
        if (slots != null) {
            if (!(slots instanceof List)) {
                throw new IOException("export tile slots not a list: " + slots);
            }
            for (Object so : (List<?>) slots) {
                if (!(so instanceof Map)) {
                    throw new IOException("export tile slot not an object: " + so);
                }
                Map<String, Object> s = (Map<String, Object>) so;
                Map<String, Object> ic = new LinkedHashMap<String, Object>();
                ic.put("Slot", Byte.valueOf((byte) (int) reqNum(s, "slot")));
                ic.put("id", Integer.valueOf((int) reqNum(s, "id")));
                ic.put("Count", Integer.valueOf((int) reqNum(s, "count")));
                ic.put("Damage", Integer.valueOf((int) reqNum(s, "damage")));
                items.add(ic);
            }
        }
        c.put("Items", items);
        if ("Furnace".equals(kind)) {
            c.put("BurnTime", Short.valueOf((short) (int) reqNum(t, "burn")));
            c.put("CookTime", Short.valueOf((short) (int) reqNum(t, "cook")));
        }
        return c;
    }

    /**
     * [L-46 勘误] 0327 读侧 Player 不可缺（§38"可缺"判决仅写侧成立——活体实锤：缺 Player
     * 进界=Entity.readFromNBT 空 Pos 列表 get(0) IOOBE 崩）。合成 13 键 Player 真件形制
     * （World2 深 dump 对榫）：Pos=List(**Double**)x3——0327 已迁 double 坐标，Float 元素
     * =进界 ClassCastException（NBTTagFloat→NBTTagDouble，活体两崩锤实）、Motion=
     * List(Double)x3、Rotation=List(Float)x2、Inventory=空 List、短整件=Health/Air/
     * Fire/HurtTime/DeathTime/AttackTime(Short)、Score(Integer)、FallDistance(Float)、
     * id="LocalPlayer"。出生位=spawn+0.5/64 脚位。
     */
    static Map<String, Object> synthPlayer(int spawnX, int spawnY, int spawnZ) {
        List<Object> pos = new ArrayList<Object>();
        pos.add(Double.valueOf(spawnX + 0.5));
        pos.add(Double.valueOf(spawnY + 0.1));
        pos.add(Double.valueOf(spawnZ + 0.5));
        List<Object> mot = new ArrayList<Object>();
        mot.add(Double.valueOf(0));
        mot.add(Double.valueOf(0));
        mot.add(Double.valueOf(0));
        List<Object> rot = new ArrayList<Object>();
        rot.add(Float.valueOf(0));
        rot.add(Float.valueOf(0));
        Map<String, Object> p = new LinkedHashMap<String, Object>();
        p.put("Motion", mot);
        p.put("Health", Short.valueOf((short) 20));
        p.put("Air", Short.valueOf((short) 300));
        p.put("Rotation", rot);
        p.put("FallDistance", Float.valueOf(0));
        p.put("Score", Integer.valueOf(0));
        p.put("Pos", pos);
        p.put("DeathTime", Short.valueOf((short) 0));
        p.put("Fire", Short.valueOf((short) 0));
        p.put("id", "LocalPlayer");
        p.put("HurtTime", Short.valueOf((short) 0));
        p.put("AttackTime", Short.valueOf((short) 0));
        p.put("Inventory", new ArrayList<Object>());
        return p;
    }

    // ---- [L-48k] 实体/玩家捕获腿（账本 §50） ----

    /** [L-48k] export 捕获键覆盖 synthPlayer 合成值（判决①）：playerMotX/Y/Z→
     *  Motion、playerYaw/playerPitch→Rotation、playerHealth→Health；
     *  键在而形制不符=响亮拒（同 playerX 三键纪律），键缺=保持合成值。 */
    @SuppressWarnings("unchecked")
    private static void applyPlayerCapture(Map<String, Object> player,
                                           Map<String, Object> export) throws IOException {
        // [L-48k] 判决①：Player 落点=Data.Player——playerX/Y/Z 在位则 Pos 亦覆盖
        // （synthPlayer 出生位=spawn+0.5/64 仅缺省回退；0327 原生读侧进界即回位）。
        Object px = export.get("playerX");
        Object py = export.get("playerY");
        Object pz = export.get("playerZ");
        if (px != null || py != null || pz != null) {
            if (!(px instanceof Number) || !(py instanceof Number) || !(pz instanceof Number)) {
                throw new IOException("export playerX/playerY/playerZ malformed");
            }
            List<Object> pos = (List<Object>) player.get("Pos");
            pos.set(0, Double.valueOf(((Number) px).doubleValue()));
            pos.set(1, Double.valueOf(((Number) py).doubleValue()));
            pos.set(2, Double.valueOf(((Number) pz).doubleValue()));
        }
        Object mx = export.get("playerMotX");
        Object my = export.get("playerMotY");
        Object mz = export.get("playerMotZ");
        if (mx != null || my != null || mz != null) {
            if (!(mx instanceof Number) || !(my instanceof Number) || !(mz instanceof Number)) {
                throw new IOException("export playerMotX/playerMotY/playerMotZ malformed");
            }
            List<Object> mot = (List<Object>) player.get("Motion");
            mot.set(0, Double.valueOf(((Number) mx).doubleValue()));
            mot.set(1, Double.valueOf(((Number) my).doubleValue()));
            mot.set(2, Double.valueOf(((Number) mz).doubleValue()));
        }
        Object yaw = export.get("playerYaw");
        Object pitch = export.get("playerPitch");
        if (yaw != null || pitch != null) {
            if (!(yaw instanceof Number) || !(pitch instanceof Number)) {
                throw new IOException("export playerYaw/playerPitch malformed");
            }
            List<Object> rot = (List<Object>) player.get("Rotation");
            rot.set(0, Float.valueOf(((Number) yaw).floatValue()));
            rot.set(1, Float.valueOf(((Number) pitch).floatValue()));
        }
        Object health = export.get("playerHealth");
        if (health != null) {
            if (!(health instanceof Number)) {
                throw new IOException("export playerHealth malformed: " + health);
            }
            player.put("Health", Short.valueOf((short) ((Number) health).intValue()));
        }
        // [L-62] 物品栏覆盖腿（账本 §62，活体"物品栏未存"写侧）：export.playerInv
        // [{s,id,count,dmg}]（saveExport 捕获，0415 Slot 约定=主 0..35/甲 100..103）
        // →Inventory 0415 键形（Slot=Byte/id=Short/Count=Byte/Damage=Short，
        // tileCompound Items 先例同型）；playerInvCur→SelectedItem(Integer)。
        // 键在形制不符=响亮拒（同 playerMot 纪律），键缺=保持空 List（旧行为）。
        Object inv = export.get("playerInv");
        if (inv != null) {
            if (!(inv instanceof List)) {
                throw new IOException("export playerInv malformed");
            }
            List<Object> out = new ArrayList<Object>();
            for (Object o : (List<?>) inv) {
                if (!(o instanceof Map)) {
                    throw new IOException("export playerInv element not an object: " + o);
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> e = (Map<String, Object>) o;
                Map<String, Object> c = new LinkedHashMap<String, Object>();
                c.put("Slot", Byte.valueOf((byte) (int) reqNum(e, "s")));
                c.put("id", Short.valueOf((short) (int) reqNum(e, "id")));
                c.put("Count", Byte.valueOf((byte) (int) reqNum(e, "count")));
                c.put("Damage", Short.valueOf((short) (int) reqNum(e, "dmg")));
                out.add(c);
            }
            player.put("Inventory", out);
        }
        Object cur = export.get("playerInvCur");
        if (cur != null) {
            if (!(cur instanceof Number)) {
                throw new IOException("export playerInvCur malformed");
            }
            player.put("SelectedItem", Integer.valueOf(((Number) cur).intValue()));
        }
    }

    /** [L-48k] export.entities 元素→0415 chunk Entities compound（键形取证见
     *  案卷 era-save-entity-player-forensics）：id/Pos(List&lt;Double&gt;)/Motion/
     *  Rotation(List&lt;Float&gt;)/FallDistance(F)/Fire(S)/Air(S=300)；
     *  health 在位=living 增量 Health(S)+HurtTime/DeathTime/AttackTime(S=0)，
     *  缺省=非 living（tnt）无四键。 */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> entityCompound(Object o) throws IOException {
        if (!(o instanceof Map)) {
            throw new IOException("export entities element not an object: " + o);
        }
        Map<String, Object> e = (Map<String, Object>) o;
        String id = reqStr(e, "kind");
        List<Object> pos = new ArrayList<Object>();
        pos.add(Double.valueOf(reqNum(e, "x")));
        pos.add(Double.valueOf(reqNum(e, "y")));
        pos.add(Double.valueOf(reqNum(e, "z")));
        List<Object> mot = new ArrayList<Object>();
        mot.add(Double.valueOf(reqNum(e, "mx")));
        mot.add(Double.valueOf(reqNum(e, "my")));
        mot.add(Double.valueOf(reqNum(e, "mz")));
        List<Object> rot = new ArrayList<Object>();
        rot.add(Float.valueOf((float) reqNum(e, "yaw")));
        rot.add(Float.valueOf((float) reqNum(e, "pitch")));
        Map<String, Object> p = new LinkedHashMap<String, Object>();
        p.put("id", id);
        p.put("Pos", pos);
        p.put("Motion", mot);
        p.put("Rotation", rot);
        p.put("FallDistance", Float.valueOf(0));
        p.put("Fire", Short.valueOf((short) 0));
        p.put("Air", Short.valueOf((short) 300));
        Object health = e.get("health");
        if (health != null) {
            if (!(health instanceof Number)) {
                throw new IOException("export entity health malformed: " + health);
            }
            p.put("Health", Short.valueOf((short) ((Number) health).intValue()));
            p.put("HurtTime", Short.valueOf((short) 0));
            p.put("DeathTime", Short.valueOf((short) 0));
            p.put("AttackTime", Short.valueOf((short) 0));
        }
        // [L-62] 掉落物 Item 件（账本 §62，活体"掉落物未存"写侧）：kind=Item 记录的
        // export.item{id,count,dmg}→0415 EntityItem 键形 Item{id:Short,Count:Byte,
        // Damage:Short}（eraReadbackEntities Item 分支消费）。键缺=mob 件零变化。
        Object item = e.get("item");
        if (item != null) {
            if (!(item instanceof Map)) {
                throw new IOException("export entity item malformed: " + item);
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> im = (Map<String, Object>) item;
            Map<String, Object> ic = new LinkedHashMap<String, Object>();
            ic.put("id", Short.valueOf((short) (int) reqNum(im, "id")));
            ic.put("Count", Byte.valueOf((byte) (int) reqNum(im, "count")));
            ic.put("Damage", Short.valueOf((short) (int) reqNum(im, "dmg")));
            p.put("Item", ic);
        }
        return p;
    }

    private static double reqNum(Map<String, Object> m, String k) throws IOException {
        Object v = m.get(k);
        if (!(v instanceof Number)) {
            throw new IOException("export entity missing/invalid " + k);
        }
        return ((Number) v).doubleValue();
    }

    /** chunk 坐标→桶键（与 WorldOps.packChunk 同构：高 32=x，低 32=z）。 */
    private static long chunkKey(int cx, int cz) {
        return (((long) cx) << 32) | (cz & 0xffffffffL);
    }

    // ---- RLE 解码（ChunkExport.rle 逆腿：`val:count|val:count`） ----

    static byte[] decodeRleBytes(String rle, int expectLen) throws IOException {
        byte[] out = new byte[expectLen];
        int pos = 0;
        if (!rle.isEmpty()) {
            for (String run : rle.split("\\|")) {
                int sep = run.indexOf(':');
                if (sep < 0) {
                    throw new IOException("bad rle run: " + run);
                }
                int v = Integer.parseInt(run.substring(0, sep));
                int cnt = Integer.parseInt(run.substring(sep + 1));
                if (v < 0 || v > 255 || cnt <= 0 || pos + cnt > expectLen) {
                    throw new IOException("bad rle run " + run + " at pos " + pos + "/" + expectLen);
                }
                java.util.Arrays.fill(out, pos, pos + cnt, (byte) v);
                pos += cnt;
            }
        }
        if (pos != expectLen) {
            throw new IOException("rle total " + pos + " != " + expectLen);
        }
        return out;
    }

    /** 展开 nibble RLE → 打包 byte[total/2]（偶 idx=低 4 位、奇=高 4 位）。 */
    static byte[] decodeRleNibbles(String rle, int total) throws IOException {
        byte[] out = new byte[total >> 1];
        int pos = 0;
        if (!rle.isEmpty()) {
            for (String run : rle.split("\\|")) {
                int sep = run.indexOf(':');
                if (sep < 0) {
                    throw new IOException("bad rle run: " + run);
                }
                int v = Integer.parseInt(run.substring(0, sep));
                int cnt = Integer.parseInt(run.substring(sep + 1));
                if (v < 0 || v > 15 || cnt <= 0 || pos + cnt > total) {
                    throw new IOException("bad nibble rle run " + run + " at pos " + pos + "/" + total);
                }
                for (int i = 0; i < cnt; i++, pos++) {
                    int b = out[pos >> 1] & 0xFF;
                    if ((pos & 1) == 0) {
                        b = b & 0xF0 | v;
                    } else {
                        b = b & 0x0F | (v << 4);
                    }
                    out[pos >> 1] = (byte) b;
                }
            }
        }
        if (pos != total) {
            throw new IOException("nibble rle total " + pos + " != " + total);
        }
        return out;
    }

    static byte[] decodeByteArray(List<?> vals, int expectLen) throws IOException {
        if (vals.size() != expectLen) {
            throw new IOException("array len " + vals.size() + " != " + expectLen);
        }
        byte[] out = new byte[expectLen];
        for (int i = 0; i < expectLen; i++) {
            long v = ((Number) vals.get(i)).longValue();
            if (v < 0 || v > 255) {
                throw new IOException("byte value out of range: " + v);
            }
            out[i] = (byte) v;
        }
        return out;
    }

    // ---- 迷你 JSON 解析（saveexport detail 专用子集：object/array/string/整数/bool/null） ----

    /** 返回 [value]；pos 游标原地推进。 */
    private static Object[] parseValue(String s, int[] p) throws IOException {
        skipWs(s, p);
        char c = peek(s, p);
        switch (c) {
            case '{': {
                LinkedHashMap<String, Object> m = new LinkedHashMap<String, Object>();
                p[0]++;
                skipWs(s, p);
                if (peek(s, p) == '}') {
                    p[0]++;
                    return new Object[]{m};
                }
                while (true) {
                    skipWs(s, p);
                    if (peek(s, p) != '"') {
                        throw new IOException("json: key expected at " + p[0]);
                    }
                    String k = (String) parseString(s, p);
                    skipWs(s, p);
                    if (peek(s, p) != ':') {
                        throw new IOException("json: ':' expected at " + p[0]);
                    }
                    p[0]++;
                    m.put(k, parseValue(s, p)[0]);
                    skipWs(s, p);
                    char d = peek(s, p);
                    p[0]++;
                    if (d == '}') {
                        return new Object[]{m};
                    }
                    if (d != ',') {
                        throw new IOException("json: ',' or '}' expected at " + p[0]);
                    }
                }
            }
            case '[': {
                ArrayList<Object> a = new ArrayList<Object>();
                p[0]++;
                skipWs(s, p);
                if (peek(s, p) == ']') {
                    p[0]++;
                    return new Object[]{a};
                }
                while (true) {
                    a.add(parseValue(s, p)[0]);
                    skipWs(s, p);
                    char d = peek(s, p);
                    p[0]++;
                    if (d == ']') {
                        return new Object[]{a};
                    }
                    if (d != ',') {
                        throw new IOException("json: ',' or ']' expected at " + p[0]);
                    }
                }
            }
            case '"':
                return new Object[]{parseString(s, p)};
            case 't':
                expect(s, p, "true");
                return new Object[]{Boolean.TRUE};
            case 'f':
                expect(s, p, "false");
                return new Object[]{Boolean.FALSE};
            case 'n':
                expect(s, p, "null");
                return new Object[]{null};
            default: {
                int start = p[0];
                while (p[0] < s.length() && "+-0123456789.eE".indexOf(s.charAt(p[0])) >= 0) {
                    p[0]++;
                }
                String num = s.substring(start, p[0]);
                if (num.isEmpty()) {
                    throw new IOException("json: unexpected char '" + c + "' at " + start);
                }
                if (num.indexOf('.') < 0 && num.indexOf('e') < 0 && num.indexOf('E') < 0) {
                    return new Object[]{Long.valueOf(num)};
                }
                return new Object[]{Double.valueOf(num)};
            }
        }
    }

    private static String parseString(String s, int[] p) throws IOException {
        StringBuilder sb = new StringBuilder();
        p[0]++; // open quote
        while (true) {
            if (p[0] >= s.length()) {
                throw new IOException("json: unterminated string");
            }
            char c = s.charAt(p[0]++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\') {
                char e = s.charAt(p[0]++);
                switch (e) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'n': sb.append('\n'); break;
                    case 't': sb.append('\t'); break;
                    case 'r': sb.append('\r'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'u':
                        sb.append((char) Integer.parseInt(s.substring(p[0], p[0] + 4), 16));
                        p[0] += 4;
                        break;
                    default:
                        throw new IOException("json: bad escape \\" + e);
                }
            } else {
                sb.append(c);
            }
        }
    }

    private static void skipWs(String s, int[] p) {
        while (p[0] < s.length() && Character.isWhitespace(s.charAt(p[0]))) {
            p[0]++;
        }
    }

    private static char peek(String s, int[] p) throws IOException {
        if (p[0] >= s.length()) {
            throw new IOException("json: unexpected end");
        }
        return s.charAt(p[0]);
    }

    private static void expect(String s, int[] p, String lit) throws IOException {
        if (!s.startsWith(lit, p[0])) {
            throw new IOException("json: expected " + lit + " at " + p[0]);
        }
        p[0] += lit.length();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asObject(Object v, String where) throws IOException {
        if (!(v instanceof Map)) {
            throw new IOException("json: root not object: " + where);
        }
        return (Map<String, Object>) v;
    }

    // ---- 取值腿 ----

    private static long reqLong(Map<String, Object> m, String k) throws IOException {
        Object v = m.get(k);
        if (!(v instanceof Number)) {
            throw new IOException("export missing/invalid " + k);
        }
        return ((Number) v).longValue();
    }

    private static String reqStr(Map<String, Object> m, String k) throws IOException {
        Object v = m.get(k);
        if (!(v instanceof String)) {
            throw new IOException("export missing/invalid " + k);
        }
        return (String) v;
    }

    private static List<?> reqList(Map<String, Object> m, String k) throws IOException {
        Object v = m.get(k);
        if (!(v instanceof List)) {
            throw new IOException("export missing/invalid " + k);
        }
        return (List<?>) v;
    }

    /** 解析 export JSON 文本（测试腿复用）。 */
    public static Map<String, Object> parse(String json) throws IOException {
        Object[] box = parseValue(json, new int[]{0});
        skipWs(json, new int[]{0});
        return asObject(box[0], "main");
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("usage: SaveAssemble <worldDir> <export.json> <seed>");
            System.err.println("  seed 必传——RandomSeed 勿填任意（§38/L275 枚举还原/派生主种子）");
            System.exit(2);
        }
        File worldDir = new File(args[0]);
        String json = new String(Files.readAllBytes(new File(args[1]).toPath()), Charset.forName("UTF-8"));
        long seed = Long.parseLong(args[2]);
        int n = assemble(worldDir, parse(json), seed);
        System.out.println("assembled worldDir=" + worldDir + " chunks=" + n + " seed=" + seed);
    }
}
