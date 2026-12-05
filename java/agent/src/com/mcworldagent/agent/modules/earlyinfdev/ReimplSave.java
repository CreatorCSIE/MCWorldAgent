package com.mcworldagent.agent.modules.earlyinfdev;

import com.mcworldagent.agent.NbtCodec;
import com.mcworldagent.agent.NoiseSeed;
import com.mcworldagent.agent.VersionRegistry;
import com.mcworldagent.agent.VersionTable;
import com.mcworldagent.agent.WorldOps;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * [L-60d 拆分③] era 外挂 save 面（账本 §60，自 WorldOps L-46/47/48 段整体迁出）：
 * saveexport 枚举腿（环∪cache∪RETAINED 三账+RLE/nibble 编码腿）、saveimport 读盘
 * 装闸腿（散件 c.*.dat→Chunk 构造+Proxy(ICPI) 换 provider+level.dat Time/spawn/
 * Player/Streams 回灌+0227 CPG.h map 直塞特形）、脏集/驱逐保留账（DIRTY_CHUNKS/
 * RETAINED）与换世界清账。op 分派门留 CommandChannel/GuiHijack 调用点，本类=执行体。
 *
 * 跨包纪律（§52 暗坑）：WorldOps 消费成员全部显式 `WorldOps.` 限定（require/
 * getLongV/getIntV/getDoubleV/worldPlayer/healthField/livingClass/setTime/setSpawn/
 * invokeSetPosRot/numTriple/numPair/eraReadbackEntities/declaredField/
 * ENTITY_ID_BY_CLASS + worldTime/spawnXYZ/ePosXYZ/eMotXYZ/eYaw/ePitch/setPosRot 槽）；
 * ReimplCore/ReimplContainers 同包裸引。
 * 线程纪律：全游戏线程（op drain 与 provider 调用同线程），缓存无锁。
 */
public final class ReimplSave {

    private ReimplSave() {
    }

    static final VersionTable T = VersionRegistry.current();

    // saveExport entity-leg method cache (own; WorldOps.entityListM no longer shared)
    private static volatile Method entityListM;
    // [L-46] B 档外挂 save 面（era 六件，账本 §39）：setBlock 单刀记脏 chunk 坐标
    // （pack=x<<32|z&0xffffffffL，key=x>>4/z>>4）；仅游戏线程读写（op 全在 tick 边界），
    // TreeSet=导出序确定性。saveFace=反射面惰性缓存（provider/Chunk/NibbleArray 字母）。
    private static final Set<Long> DIRTY_CHUNKS = new TreeSet<Long>();
    // [L-48a] 脏件保留腿（账本 §22⑤ 高危点收口）：LOSG 环数组 slot=x&31|(z&31)<<5
    // 覆盖=旧件脱钩永失。Proxy miss 路径在委托前抓"即将被覆盖槽位"的旧件——
    // 脏且未缓存者五数组引用接管入 RETAINED（旧件脱钩后无人再引用，零拷贝零新钩；
    // 未改件不抓=驱逐无损，靠 48b 噪声种子腿再生）。saveExport 枚举=环∪cache∪RETAINED。
    // TreeMap=导出序确定（pack 升序）。仅游戏线程访问（ProviderHandler 与 op 同线程）。
    private static final Map<Long, Retained> RETAINED = new TreeMap<Long, Retained>();

    /** [L-48a] 被驱逐脏件的数组快照（引用接管，非拷贝）。 */
    static final class Retained {
        int x, z;
        byte[] blocks, data, sky, light, height; // data/sky/light=nibble 展开 byte[16384]
    }

    private static volatile SaveFace saveFace;
    // [L-47] saveimport 会话（§22⑤ LOAD 腿兑现，0313+ 五件）：provider 换 Proxy 后
    // 原 provider（LOSG）与注入缓存的唯一账。仅游戏线程访问（op drain+provider 调用同线程）。
    private static volatile ImportSession importSession;

    static final class ImportSession {
        Object delegate;          // 原 provider（LOSG 实例，Proxy 的下游）
        Object proxy;             // 装在 World.providerF 上的 Proxy(ICPI)
        final Map<Long, Object> cache = new HashMap<Long, Object>(); // pack(x,z)→Chunk
    }

    private static final class SaveFace {
        Field provider;     // World 字段
        Field chunkArray;   // provider Chunk[]（0313+）
        Field chunkMap;     // provider Map（0227）
        Field blocks;       // Chunk byte[32768]
        Field data, sky, blockLight;   // Chunk NibbleArray 字段（0227 null）
        Field height;       // Chunk heightMap byte[256]（0227 null）
        Field nibble;       // NibbleArray 内 byte[]（0227 null）
        Field posX, posZ;   // 0313+=Chunk 坐标字段；0227=Map 键字段（按 key 实例解析）
        Method isAt;        // Chunk isAtLocation (II)Z（0227 null）
        boolean mapMode;    // true=0227（Map<ChunkPosition,Chunk>）
    }

    /**
     * [L-46] 外挂 save 导出（op=saveexport，era 六件专用，账本 §39 钉表）：
     * 枚举 provider 容器（0313+=Chunk[1024] 环数组 slot=x&31|(z&31)<<5；0227=
     * Map<ChunkPosition,Chunk>）→逐 chunk slot↔坐标+isAtLocation 双校验→
     * 五数组（0227 仅 blocks）RLE 出 JSON detail。agent 零碰盘——落盘=storage 侧
     * SaveAssemble 离线组装 0327 格式（§38 写侧模板）。
     * dirtyOnly=true 只导脏集；否则全 loaded+dirtyMissing 交叉账。[L-48a] 起脏件被
     * 环数组驱逐不再永失——Proxy miss 路径先抓入 RETAINED 并随枚举导出，
     * dirtyMissing 只剩"保留腿装闸前的历史驱逐"（纪律"改完即存勿攒批"仍适用）。
     * 编码与 ChunkExport 读侧逐键同形：blocks/data/skyLight/blockLight RLE
     * `val:count|`（nibble 偶低奇高展开）、heightMap=无符号 byte 数组——
     * 往返对榫腿（StorageTest 组装→ChunkExport 读回）。
     */
    public static String saveExport(Object world, boolean dirtyOnly) throws Exception {
        WorldOps.require("providerF", T.providerF);
        WorldOps.require("chunkBlocksF", T.chunkBlocksF);
        SaveFace f = saveFace(world);
        Object prov = f.provider.get(world);
        // [L-47] saveimport 装闸后 provider=Proxy：环数组账在 delegate（LOSG）上读，
        // 注入缓存件在环数组段后补集枚举（自读自写对账腿）。
        ImportSession is = importSession;
        boolean proxyActive = is != null && prov == is.proxy;
        if (proxyActive) {
            prov = is.delegate;
        }
        StringBuilder sb = new StringBuilder(65536);
        sb.append("{\"versionId\":\"").append(T.versionId).append('"');
        if (WorldOps.worldTime != null) {
            sb.append(",\"time\":").append(WorldOps.getLongV(WorldOps.worldTime, world));
        }
        if (WorldOps.spawnX != null && WorldOps.spawnY != null && WorldOps.spawnZ != null) {
            sb.append(",\"spawnX\":").append(WorldOps.getIntV(WorldOps.spawnX, world))
                    .append(",\"spawnY\":").append(WorldOps.getIntV(WorldOps.spawnY, world))
                    .append(",\"spawnZ\":").append(WorldOps.getIntV(WorldOps.spawnZ, world));
        }
        // [L-48g] 玩家坐标腿（存盘不保位 bug：load 后只回灌 spawn，玩家回不到
        // 上次位置）。tp 面未钉（worldPlayer UnsupportedOp）/玩家未就绪（null/
        // 空表 Rejected）/字段未解析（ePos* null）=静默跳过三键（旧 export 形制
        // 兼容）；非有限值=跳过——JSON 不产 NaN/Infinity。
        try {
            Object p = WorldOps.worldPlayer(world);
            if (p != null && WorldOps.ePosX != null && WorldOps.ePosY != null && WorldOps.ePosZ != null) {
                double px = WorldOps.getDoubleV(WorldOps.ePosX, p);
                double py = WorldOps.getDoubleV(WorldOps.ePosY, p);
                double pz = WorldOps.getDoubleV(WorldOps.ePosZ, p);
                if (Double.isFinite(px) && Double.isFinite(py) && Double.isFinite(pz)) {
                    sb.append(",\"playerX\":").append(px)
                            .append(",\"playerY\":").append(py)
                            .append(",\"playerZ\":").append(pz);
                }
                // [L-48k] 玩家姿态/生命捕获腿（账本 §50，Data.Player 覆盖值源）：
                // 静默跳过纪律同 playerX——字段未解析=无键（SaveAssemble 回退
                // spawn 合成=旧行为）；非有限值=跳过（JSON 不产 NaN/Infinity）。
                if (WorldOps.eMotX != null && WorldOps.eMotY != null && WorldOps.eMotZ != null) {
                    double mx = WorldOps.getDoubleV(WorldOps.eMotX, p);
                    double my = WorldOps.getDoubleV(WorldOps.eMotY, p);
                    double mz = WorldOps.getDoubleV(WorldOps.eMotZ, p);
                    if (Double.isFinite(mx) && Double.isFinite(my) && Double.isFinite(mz)) {
                        sb.append(",\"playerMotX\":").append(mx)
                                .append(",\"playerMotY\":").append(my)
                                .append(",\"playerMotZ\":").append(mz);
                    }
                }
                if (WorldOps.eYaw != null && WorldOps.ePitch != null) {
                    float yaw = WorldOps.eYaw.getFloat(p);
                    float pitch = WorldOps.ePitch.getFloat(p);
                    if (Float.isFinite(yaw) && Float.isFinite(pitch)) {
                        sb.append(",\"playerYaw\":").append(yaw)
                                .append(",\"playerPitch\":").append(pitch);
                    }
                }
                try {
                    sb.append(",\"playerHealth\":").append(WorldOps.healthField(world, p).getInt(p));
                } catch (Exception ignored) {
                    // health 面不可达=无键（读侧回退 Health=20 合成值）
                }
                // [L-62 玩家物品栏捕获腿]（账本 §62，活体"物品栏未存"）：invF/invMainF/
                // invArmorF/invCurF 六件全钉（0316+ JSON 补钉批）。0415 Slot 约定=
                // 主仓 0..len-1、甲 100..103。静默跳过纪律同 playerX：面不可达=省键
                // （SaveAssemble 保持 synthPlayer 空 Inventory=旧行为零变化）。
                if (T.invF != null && T.invMainF != null) {
                    try {
                        Object inv = WorldOps.declaredField(p.getClass(), T.invF).get(p);
                        if (inv != null) {
                            Object[] main = (Object[]) WorldOps.declaredField(
                                    inv.getClass(), T.invMainF).get(inv);
                            Object[] armor = T.invArmorF == null ? null
                                    : (Object[]) WorldOps.declaredField(
                                            inv.getClass(), T.invArmorF).get(inv);
                            StringBuilder invSb = new StringBuilder();
                            for (int si = 0; main != null && si < main.length; si++) {
                                appendItemStack(invSb, main[si], si);
                            }
                            for (int si = 0; armor != null && si < armor.length; si++) {
                                appendItemStack(invSb, armor[si], 100 + si);
                            }
                            if (invSb.length() > 0) {
                                sb.append(",\"playerInv\":[").append(invSb).append(']');
                            }
                            if (T.invCurF != null) {
                                sb.append(",\"playerInvCur\":")
                                        .append(WorldOps.declaredField(inv.getClass(),
                                                T.invCurF).getInt(inv));
                            }
                        }
                    } catch (Exception ignored) {
                        // inventory 面不可达=省键（读侧保持现仓）
                    }
                }
            }
        } catch (Exception ignore) {
            // 玩家面不可用=旧行为（无键）
        }
        // [L-48k] 实体捕获腿（账本 §50，用户判决②）：0316+ T.entityListM 已钉才有
        // entities 键；0227/0313 天然未钉=无键→SaveAssemble 只写空 Entities 占位。
        // per-instance 解析纪律同 entitylist（假类缓存坑）；跳过 worldPlayer 实例
        // （玩家走 Data.Player 腿）；未知类/字段不可达/非有限值=跳过计数。
        StringBuilder entSb = new StringBuilder();
        int entSkipped = 0;
        if (T.entityListM != null || ReimplCore.active()) {
            try {
                List<?> es;
                if (T.entityListM != null) {
                    Method elm = entityListM;
                    if (elm == null) {
                        elm = world.getClass().getMethod(T.entityListM);
                        entityListM = elm;
                    }
                    es = (List<?>) elm.invoke(world);
                } else {
                    // [E2] era 值腿（账本 §52）：0227/0313 无游戏实体列表——
                    // agent 双轨权威表即活体表（判决②键位本批接值）。
                    es = ReimplCore.list(world);
                }
                Object pl = null;
                try {
                    pl = WorldOps.worldPlayer(world);
                } catch (Exception ignore) {
                }
                Class<?> living = WorldOps.livingClass(world);
                for (Object e : es) {
                    if (e == pl) {
                        continue;
                    }
                    Class<?> ec = e.getClass();
                    String id = WorldOps.ENTITY_ID_BY_CLASS.get(ec.getName());
                    if (id == null) {
                        // [L-62 掉落物捕获腿]（账本 §62，活体"掉落物未存"）：EntityItem
                        // 不在 mob 反查表=旧腿吞进 entSkipped。六件 itemEntityG/eiItemF
                        // 已钉（0320+ JSON 补钉）→kind=Item 件（含 item 三键），
                        // 读回腿=WorldOps.eraReadbackEntities Item 分支。
                        if (T.itemEntityG != null && ec.getName().equals(T.itemEntityG)
                                && appendItemEntity(entSb, e, ec)) {
                            continue;
                        }
                        entSkipped++;
                        continue;
                    }
                    try {
                        double ex = ec.getField(T.posXF).getDouble(e);
                        double ey = ec.getField(T.posYF).getDouble(e);
                        double ez = ec.getField(T.posZF).getDouble(e);
                        double emx = ec.getField(T.motXF).getDouble(e);
                        double emy = ec.getField(T.motYF).getDouble(e);
                        double emz = ec.getField(T.motZF).getDouble(e);
                        float eyaw = ec.getField(T.yawF).getFloat(e);
                        float epitch = ec.getField(T.pitchF).getFloat(e);
                        if (!(Double.isFinite(ex) && Double.isFinite(ey) && Double.isFinite(ez)
                                && Double.isFinite(emx) && Double.isFinite(emy) && Double.isFinite(emz))) {
                            entSkipped++;
                            continue;
                        }
                        if (entSb.length() > 0) {
                            entSb.append(',');
                        }
                        entSb.append("{\"kind\":\"").append(id)
                                .append("\",\"x\":").append(ex)
                                .append(",\"y\":").append(ey)
                                .append(",\"z\":").append(ez)
                                .append(",\"mx\":").append(emx)
                                .append(",\"my\":").append(emy)
                                .append(",\"mz\":").append(emz)
                                .append(",\"yaw\":").append(eyaw)
                                .append(",\"pitch\":").append(epitch);
                        if (living != null && living.isInstance(e)) {
                            try {
                                entSb.append(",\"health\":")
                                        .append(WorldOps.healthField(world, e).getInt(e));
                            } catch (Exception ignored) {
                                // health 面 miss=省略键（读侧按非 living 形制）
                            }
                        }
                        entSb.append('}');
                    } catch (Exception ignore) {
                        entSkipped++;
                    }
                }
            } catch (Exception ignore) {
                entSb.setLength(0); // 实体面调用失败=无键（旧 export 形制兼容）
                entSkipped = 0;
            }
        }
        Set<Long> emitted = new HashSet<Long>();
        int conflicts = 0;
        int retained = 0; // [L-48a] 本批导出中来自 RETAINED 的件数
        sb.append(",\"chunks\":[");
        boolean first = true;
        if (f.mapMode) {
            Map<?, ?> m = (Map<?, ?>) f.chunkMap.get(prov);
            for (Map.Entry<?, ?> e : m.entrySet()) {
                Object key = e.getKey();
                if (f.blocks == null) { // 键/块类首件惰性解析（零硬编码类名）
                    f.blocks = WorldOps.declaredField(e.getValue().getClass(), T.chunkBlocksF);
                    f.posX = WorldOps.declaredField(key.getClass(), T.chunkPosXF);
                    f.posZ = WorldOps.declaredField(key.getClass(), T.chunkPosZF);
                }
                int x = f.posX.getInt(key);
                int z = f.posZ.getInt(key);
                long pk = packChunk(x, z);
                if (dirtyOnly && !DIRTY_CHUNKS.contains(pk)) {
                    continue;
                }
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append("{\"x\":").append(x).append(",\"z\":").append(z);
                appendRleBytes(sb, "blocks", (byte[]) f.blocks.get(e.getValue()));
                sb.append('}');
                emitted.add(pk);
            }
        } else {
            // [L-47] Proxy 装闸时游戏真值=缓存优先（注入件覆盖环上旧件；环件被
            // provider 路遮蔽不再可达），环数组只补缓存外坐标。
            Object[] arr = (Object[]) f.chunkArray.get(prov);
            for (int slot = 0; slot < arr.length; slot++) {
                Object c = arr[slot];
                if (c == null) {
                    continue;
                }
                int x = f.posX.getInt(c);
                int z = f.posZ.getInt(c);
                long pkRing = packChunk(x, z);
                if (proxyActive && is.cache.containsKey(Long.valueOf(pkRing))) {
                    continue; // 缓存件为准，环上同坐标=被遮蔽旧件
                }
                if ((((x & 31) | ((z & 31) << 5)) != slot)
                        || !((Boolean) f.isAt.invoke(c, Integer.valueOf(x), Integer.valueOf(z)))
                                .booleanValue()) {
                    conflicts++; // 槽位冲突/错位件=环数组覆盖现场，跳过不入账
                    continue;
                }
                long pk = packChunk(x, z);
                if (dirtyOnly && !DIRTY_CHUNKS.contains(pk)) {
                    continue;
                }
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append("{\"x\":").append(x).append(",\"z\":").append(z);
                appendRleBytes(sb, "blocks", (byte[]) f.blocks.get(c));
                if (f.nibble != null) {
                    appendRleNibble(sb, "data", (byte[]) f.nibble.get(f.data.get(c)));
                    appendRleNibble(sb, "skyLight", (byte[]) f.nibble.get(f.sky.get(c)));
                    appendRleNibble(sb, "blockLight", (byte[]) f.nibble.get(f.blockLight.get(c)));
                }
                if (f.height != null) {
                    appendByteArray(sb, "heightMap", (byte[]) f.height.get(c));
                }
                sb.append('}');
                emitted.add(pk);
            }
            // [L-47] Proxy 注入缓存补集（环外/被覆盖件——自读自写闭环账）
            if (proxyActive) {
                for (Map.Entry<Long, Object> e : is.cache.entrySet()) {
                    long pk = e.getKey().longValue();
                    if (emitted.contains(Long.valueOf(pk))) {
                        continue;
                    }
                    Object c = e.getValue();
                    if (dirtyOnly && !DIRTY_CHUNKS.contains(Long.valueOf(pk))) {
                        continue;
                    }
                    int x = f.posX.getInt(c);
                    int z = f.posZ.getInt(c);
                    if (!first) {
                        sb.append(',');
                    }
                    first = false;
                    sb.append("{\"x\":").append(x).append(",\"z\":").append(z);
                    appendRleBytes(sb, "blocks", (byte[]) f.blocks.get(c));
                    if (f.nibble != null) {
                        appendRleNibble(sb, "data", (byte[]) f.nibble.get(f.data.get(c)));
                        appendRleNibble(sb, "skyLight", (byte[]) f.nibble.get(f.sky.get(c)));
                        appendRleNibble(sb, "blockLight", (byte[]) f.nibble.get(f.blockLight.get(c)));
                    }
                    if (f.height != null) {
                        appendByteArray(sb, "heightMap", (byte[]) f.height.get(c));
                    }
                    sb.append('}');
                    emitted.add(Long.valueOf(pk));
                }
            }
            // [L-48a] 驱逐保留补集：miss 路径抓下的脏件（已脱环，数组引用接管）。
            // RETAINED 成员按构造皆脏，dirtyOnly 过滤天然通过，不再入 dirtyMissing。
            for (Map.Entry<Long, Retained> e : RETAINED.entrySet()) {
                long pk = e.getKey().longValue();
                if (emitted.contains(Long.valueOf(pk))) {
                    continue;
                }
                Retained r = e.getValue();
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append("{\"x\":").append(r.x).append(",\"z\":").append(r.z);
                appendRleBytes(sb, "blocks", r.blocks);
                if (r.data != null) {
                    appendRleNibble(sb, "data", r.data);
                    appendRleNibble(sb, "skyLight", r.sky);
                    appendRleNibble(sb, "blockLight", r.light);
                }
                if (r.height != null) {
                    appendByteArray(sb, "heightMap", r.height);
                }
                sb.append('}');
                emitted.add(Long.valueOf(pk));
                retained++;
            }
        }
        sb.append(']');
        sb.append(",\"loaded\":").append(emitted.size());
        if (conflicts > 0) {
            sb.append(",\"slotConflicts\":").append(conflicts);
        }
        if (retained > 0) {
            sb.append(",\"retained\":").append(retained);
        }
        // [L-48b] 噪声种子腿：Perlin 构造流 2²² 枚举还原（账本 §39⑩）。
        // capture 对象=裸 LOSG（proxyActive 时 prov 已解回 delegate）；
        // 0227 mapMode=噪声腿未取证另批（与 saveimport 0227 腿同纪律），跳过不炸账。
        if (!f.mapMode) {
            NoiseSeed.Captured ns = NoiseSeed.capture(prov);
            sb.append(",\"streams\":[");
            for (int i = 0; i < ns.seeds.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(ns.seeds[i]);
            }
            sb.append(']').append(",\"streamOrigin\":\"").append(ns.origin).append('"');
        }
        // [L-48k] 实体捕获段（SaveAssemble 按 floor>>>4 游戏约定分桶进 chunk Entities；
        // entitiesSkipped=未知类/字段不可达计数账）
        if (entSb.length() > 0) {
            sb.append(",\"entities\":[").append(entSb).append(']');
        }
        if (entSkipped > 0) {
            sb.append(",\"entitiesSkipped\":").append(entSkipped);
        }
        // [E1] 容器 TE 捕获段（账本 §52）：0227/0313 agent 登记表→export.tiles
        // →SaveAssemble 分桶进 chunk TileEntities(0415 形)。无件=省键。
        if (ReimplContainers.active()) {
            try {
                String tiles = ReimplContainers.exportTiles(world);
                if (tiles.length() > 0) {
                    sb.append(",\"tiles\":[").append(tiles).append(']');
                }
            } catch (Exception ignore) {
                // TE 面失败=省键（不炸 saveexport 主账）
            }
        }
        sb.append(",\"dirtyMissing\":[");
        boolean fmiss = true;
        for (Long d : DIRTY_CHUNKS) {
            if (!emitted.contains(d)) {
                if (!fmiss) {
                    sb.append(',');
                }
                fmiss = false;
                sb.append(unpackX(d)).append(',').append(unpackZ(d));
            }
        }
        sb.append("]}");
        return sb.toString();
    }

    /** [L-62] EntityItem→entities 记录（kind=Item+item 三键）。坐标/stack/itemStack
     *  面不可达或非有限=false（调用方计 entSkipped，零半途逗号污染）。 */
    private static boolean appendItemEntity(StringBuilder entSb, Object e, Class<?> ec) {
        try {
            double ex = ec.getField(T.posXF).getDouble(e);
            double ey = ec.getField(T.posYF).getDouble(e);
            double ez = ec.getField(T.posZF).getDouble(e);
            double emx = ec.getField(T.motXF).getDouble(e);
            double emy = ec.getField(T.motYF).getDouble(e);
            double emz = ec.getField(T.motZF).getDouble(e);
            float eyaw = ec.getField(T.yawF).getFloat(e);
            float epitch = ec.getField(T.pitchF).getFloat(e);
            if (!(Double.isFinite(ex) && Double.isFinite(ey) && Double.isFinite(ez)
                    && Double.isFinite(emx) && Double.isFinite(emy) && Double.isFinite(emz))) {
                return false;
            }
            Object stack = ec.getField(T.eiItemF).get(e);
            if (stack == null) {
                return false;
            }
            Class<?> sc = stack.getClass();
            int sid = sc.getField(T.isIdF).getInt(stack);
            int scnt = sc.getField(T.isCountF).getInt(stack);
            int sdmg = sc.getField(T.isDmgF).getInt(stack);
            if (entSb.length() > 0) {
                entSb.append(',');
            }
            entSb.append("{\"kind\":\"Item\"")
                    .append(",\"x\":").append(ex)
                    .append(",\"y\":").append(ey)
                    .append(",\"z\":").append(ez)
                    .append(",\"mx\":").append(emx)
                    .append(",\"my\":").append(emy)
                    .append(",\"mz\":").append(emz)
                    .append(",\"yaw\":").append(eyaw)
                    .append(",\"pitch\":").append(epitch)
                    .append(",\"item\":{\"id\":").append(sid)
                    .append(",\"count\":").append(scnt)
                    .append(",\"dmg\":").append(sdmg).append("}}");
            return true;
        } catch (Exception ignore) {
            return false;
        }
    }

    /** [L-62] ItemStack 构造（saveimport 物品栏回灌；配方同 WorldOps 掉落物读回腿：
     *  public (II)V；dmg≠0=private (III)V getDeclaredConstructor+setAccessible——
     *  0313 javap 实锤 private）。面不可达=null（调用方计跳过）。 */
    private static Object makeItemStack(Object world, int id, int count, int dmg) {
        try {
            ClassLoader cl = world.getClass().getClassLoader();
            Class<?> isC = Class.forName(T.itemStackClassG, false, cl);
            if (dmg == 0) {
                return isC.getConstructor(int.class, int.class).newInstance(
                        Integer.valueOf(id), Integer.valueOf(count));
            }
            Constructor<?> c3 = isC.getDeclaredConstructor(
                    int.class, int.class, int.class);
            c3.setAccessible(true);
            return c3.newInstance(Integer.valueOf(id), Integer.valueOf(count),
                    Integer.valueOf(dmg));
        } catch (Exception ignore) {
            return null;
        }
    }

    /** [L-62] ItemStack→playerInv 元素（null 槽=跳过；先读三键后落子=面不可达
     *  单件跳过零逗号污染）。 */
    private static void appendItemStack(StringBuilder invSb, Object stack, int slot) {
        if (stack == null) {
            return;
        }
        try {
            Class<?> sc = stack.getClass();
            int id = sc.getField(T.isIdF).getInt(stack);
            int cnt = sc.getField(T.isCountF).getInt(stack);
            int dmg = sc.getField(T.isDmgF).getInt(stack);
            if (invSb.length() > 0) {
                invSb.append(',');
            }
            invSb.append("{\"s\":").append(slot)
                    .append(",\"id\":").append(id)
                    .append(",\"count\":").append(cnt)
                    .append(",\"dmg\":").append(dmg)
                    .append('}');
        } catch (Exception ignore) {
            // 单件面不可达=跳过
        }
    }

    /** [L-46] save-export 反射面惰性解析（仅游戏线程；缓存=当前代，跨代防污染同
     *  cachedBlockList 纪律——resolve 首行清 saveFace）。 */
    private static SaveFace saveFace(Object world) throws Exception {
        SaveFace f = saveFace;
        if (f != null) {
            return f;
        }
        f = new SaveFace();
        f.provider = WorldOps.declaredField(world.getClass(), T.providerF);
        Object prov = f.provider.get(world);
        Class<?> pc = prov.getClass();
        if (T.chunkArrayF != null) {
            f.chunkArray = WorldOps.declaredField(pc, T.chunkArrayF);
            Class<?> cc = f.chunkArray.getType().getComponentType();
            f.blocks = WorldOps.declaredField(cc, T.chunkBlocksF);
            if (T.chunkDataF != null) {
                f.data = WorldOps.declaredField(cc, T.chunkDataF);
                f.sky = WorldOps.declaredField(cc, T.chunkSkyF);
                f.blockLight = WorldOps.declaredField(cc, T.chunkBlockLightF);
                f.nibble = WorldOps.declaredField(f.data.getType(), T.chunkNibbleF);
            }
            if (T.chunkHeightF != null) {
                f.height = WorldOps.declaredField(cc, T.chunkHeightF);
            }
            f.posX = WorldOps.declaredField(cc, T.chunkPosXF);
            f.posZ = WorldOps.declaredField(cc, T.chunkPosZF);
            f.isAt = cc.getDeclaredMethod(T.chunkIsAtM, int.class, int.class);
            f.isAt.setAccessible(true);
        } else {
            f.mapMode = true; // 0227：Map<ChunkPosition,Chunk>，键 public a/b=x/z
            f.chunkMap = WorldOps.declaredField(pc, T.chunkMapF);
        }
        saveFace = f;
        return f;
    }

    private static long packChunk(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    /** [L-48a] 脏件快照（引用接管，非拷贝）入 RETAINED。仅游戏线程。 */
    private static void retainSnapshot(SaveFace f, Object c, int x, int z) throws Exception {
        Retained r = new Retained();
        r.x = x;
        r.z = z;
        r.blocks = (byte[]) f.blocks.get(c);
        if (f.nibble != null) {
            r.data = (byte[]) f.nibble.get(f.data.get(c));
            r.sky = (byte[]) f.nibble.get(f.sky.get(c));
            r.light = (byte[]) f.nibble.get(f.blockLight.get(c));
        }
        if (f.height != null) {
            r.height = (byte[]) f.height.get(c);
        }
        RETAINED.put(Long.valueOf(packChunk(x, z)), r);
    }

    /** [L-48a] 装闸时刻环数组全扫：已在环上、属脏集、未入 RETAINED 的件先接管理。
     *  与 cache 重叠无害（saveExport 判序=cache 先、RETAINED 补集去重）。 */
    private static void retainRingDirty(Object[] arr, SaveFace f) throws Exception {
        for (int slot = 0; slot < arr.length; slot++) {
            Object c = arr[slot];
            if (c == null) {
                continue;
            }
            int x = f.posX.getInt(c);
            int z = f.posZ.getInt(c);
            Long key = Long.valueOf(packChunk(x, z));
            if (RETAINED.containsKey(key) || !DIRTY_CHUNKS.contains(key)) {
                continue;
            }
            retainSnapshot(f, c, x, z);
        }
    }

    private static int unpackX(Long p) {
        return (int) (p.longValue() >> 32);
    }

    private static int unpackZ(Long p) {
        return (int) p.longValue();
    }

    /**
     * [L-47] saveimport（§22⑤ LOAD 腿兑现，era 自读自写=给无存档版本接入存档功能）：
     * 读 0327 格式世界目录（level.dat + 散件 c.&lt;b36&gt;/&lt;b36&gt;/c.*.dat，SaveAssemble 输出
     * 同形；命令通道 MAX_FILE=4096 装不下单件 17KB，磁盘读路线=唯一解）→
     * Chunk public 构造器 (World,byte[],II)（§22① 六件全在位）+ NibbleArray(int) 构造器
     * + 反射写 private byte[]（六件无 (byte[]) 构造器=0327 独有腿）→ q/u 字段换
     * Proxy(ICPI)：b(II) 命中回缓存、miss 调原 provider 入缓存（顺带治好原版失忆=
     * §22⑤）；a(II)Z 命中或委托；第三腿（0313 a()V／0320+ a(ICPI,II)V）纯委托——
     * 方法按 (II)+返回型分派（接口仅 2~3 法，字母 a/b 五件恒定，零新表槽）。
     * 回灌腿=setTime/setSpawn（L-22 类型自适应复用）。0227=CPG.h map 直塞另批
     * （本腿 require chunkArrayF 响亮 UNSUPPORTED）；[L-48b] 噪声种子腿已兑现：
     * level.dat Data.MCA{Origin,Mode=captured,Streams} 装闸前对裸 LOSG 重放
     * Perlin 数组（账本 §39⑩），未落盘区块再生=旧会话逐位；RandomSeed 记账回显照旧。
     * 覆写纪律（12-01 会话）：Proxy 缓存命中先于 LOSG 环数组=注入件天然等生成完成。
     * 仅游戏线程（op drain 与 provider 调用同线程，缓存 HashMap 无锁）。
     */
    public static String saveImport(Object world, File dir) throws Exception {
        WorldOps.require("providerF", T.providerF);
        // [E2] 0227 map 直塞腿兑现（§22⑤ 设计、账本 §52）：chunkArrayF 未钉而
        // chunkMapF 已钉=CPG.h Map<ChunkPosition,Chunk> 直塞——Chunk(CPG,byte[])、
        // ChunkPosition(CPG,II) 全 public 实 ctor（javap 实锤），0227 无 ICPI=
        // provider 即真对象、无 Proxy 装闸。0313+ 现腿逐字不动。
        WorldOps.require("chunkArrayF|chunkMapF",
                T.chunkArrayF != null ? T.chunkArrayF : T.chunkMapF);
        final boolean mapMode = T.chunkArrayF == null;
        SaveFace f = saveFace(world);
        Object prov = f.provider.get(world);
        ImportSession is = importSession;
        boolean installed = !mapMode && is != null && prov == is.proxy;
        Object delegate = installed ? is.delegate : prov;
        // [L-48a] 装闸前先扫一遍环数组：本会话已在环上、但不在导入集内的脏件
        // （典型=先 place 后 saveimport 的时序）此刻还没经过 miss 腿，
        // 不补这一刀就要等驱逐才入 RETAINED，中途换世界即永失。
        if (!installed && !mapMode) {
            retainRingDirty((Object[]) f.chunkArray.get(delegate), f);
        }
        if (!installed && !mapMode) {
            is = new ImportSession();
            is.delegate = delegate;
        }
        Class<?> cc;
        Constructor<?> chunkCtor;
        Constructor<?> nibCtor = null;
        if (mapMode) {
            cc = null;
            chunkCtor = null; // 键/块类=map 首件惰性解析（同 saveExport 纪律）
        } else {
            cc = f.chunkArray.getType().getComponentType();
            chunkCtor = cc.getConstructor(world.getClass(), byte[].class,
                    int.class, int.class); // §22① public (World,byte[],II)V 六件全同形
            chunkCtor.setAccessible(true); // era 混淆类=包私有（public 成员≠类可访问，l47si1 实锤）
            nibCtor = f.data.getType().getConstructor(int.class); // e.c(int)size
            nibCtor.setAccessible(true);
        }
        // ---- 散件读入（递归扫 c.*.dat，坐标以 NBT xPos/zPos 为真，文件名仅导航） ----
        int imported = 0;
        int skipped = 0;
        java.util.List<String> bad = new java.util.ArrayList<String>();
        // [E2] era 读回收集（0415 键形，账本 §52）：chunk dat Entities/TileEntities
        // 值腿（saveExport tiles 段+SaveAssemble 分桶的逆腿）。
        // [持久化收口批] 收集门扩原生世代：0316+ 无 entityMapClassG 但有
        // spawnEntityM——import 语义=含实体复原，dat Entities 键必须照收
        // （旧门只认双轨=0316+ 实体永不回灌，本轮活测实锤）。
        java.util.List<Object> eraEnts = (ReimplCore.active() || T.spawnEntityM != null)
                ? new java.util.ArrayList<Object>() : null;
        java.util.List<Object> eraTiles = ReimplContainers.active()
                ? new java.util.ArrayList<Object>() : null;
        Map<Object, Object> cpgMap = null; // map 直塞（0227）：CPG.h 真图+惰性 ctor
        Constructor<?> posCtor = null;
        File[] sub = dir.listFiles();
        if (sub == null) {
            throw new WorldOps.Rejected("saveimport: dir not readable: " + dir.getPath());
        }
        for (File d : sub) {
            if (!d.isDirectory()) {
                continue;
            }
            File[] deep = d.listFiles();
            if (deep == null) {
                continue;
            }
            for (File dd : deep) {
                if (!dd.isDirectory()) {
                    continue;
                }
                File[] files = dd.listFiles();
                if (files == null) {
                    continue;
                }
                for (File cf : files) {
                    String nm = cf.getName();
                    if (!nm.startsWith("c.") || !nm.endsWith(".dat")) {
                        continue;
                    }
                    Map<String, Object> lvl = readChunkDat(cf);
                    if (lvl == null) {
                        skipped++;
                        bad.add(nm);
                        continue;
                    }
                    int x = (int) ((Number) lvl.get("xPos")).intValue();
                    int z = (int) ((Number) lvl.get("zPos")).intValue();
                    byte[] blocks = (byte[]) lvl.get("Blocks");
                    if (blocks == null || blocks.length != 32768) {
                        skipped++;
                        bad.add(nm + " blocks");
                        continue;
                    }
                    if (mapMode) {
                        // [E2] 0227 CPG.h 直塞（§22⑤）：键/块类=map 首件运行时取，
                        // 无 ICPI=不装 Proxy，游戏 provider 直读 map。
                        if (eraEnts != null) {
                            Object el = lvl.get("Entities");
                            if (el instanceof java.util.List) {
                                eraEnts.addAll((java.util.List<?>) el);
                            }
                        }
                        if (eraTiles != null) {
                            Object tl = lvl.get("TileEntities");
                            if (tl instanceof java.util.List) {
                                eraTiles.addAll((java.util.List<?>) tl);
                            }
                        }
                        if (cpgMap == null) {
                            cpgMap = (Map<Object, Object>) f.chunkMap.get(prov);
                            if (cpgMap.isEmpty()) {
                                throw new WorldOps.UnsupportedOp("saveimport 0227: empty CPG map");
                            }
                            Map.Entry<Object, Object> any = cpgMap.entrySet().iterator().next();
                            Class<?> pc = prov.getClass();
                            chunkCtor = any.getValue().getClass().getConstructor(pc, byte[].class);
                            posCtor = any.getKey().getClass().getConstructor(pc, int.class,
                                    int.class);
                            chunkCtor.setAccessible(true);
                            posCtor.setAccessible(true);
                        }
                        Object ch = chunkCtor.newInstance(prov, blocks);
                        Object pos = posCtor.newInstance(prov, Integer.valueOf(x),
                                Integer.valueOf(z));
                        cpgMap.put(pos, ch);
                        imported++;
                        continue;
                    }
                    if (eraEnts != null) {
                        Object el = lvl.get("Entities");
                        if (el instanceof java.util.List) {
                            eraEnts.addAll((java.util.List<?>) el);
                        }
                    }
                    if (eraTiles != null) {
                        Object tl = lvl.get("TileEntities");
                        if (tl instanceof java.util.List) {
                            eraTiles.addAll((java.util.List<?>) tl);
                        }
                    }
                    Object ch = chunkCtor.newInstance(world, blocks, Integer.valueOf(x),
                            Integer.valueOf(z));
                    byte[] data = (byte[]) lvl.get("Data");
                    byte[] sky = (byte[]) lvl.get("SkyLight");
                    byte[] light = (byte[]) lvl.get("BlockLight");
                    byte[] height = (byte[]) lvl.get("HeightMap");
                    if (data != null && sky != null && light != null) {
                        f.data.set(ch, nibFrom(nibCtor, f, data, nm, "Data"));
                        f.sky.set(ch, nibFrom(nibCtor, f, sky, nm, "SkyLight"));
                        f.blockLight.set(ch, nibFrom(nibCtor, f, light, nm, "BlockLight"));
                    }
                    if (height != null && height.length == 256) {
                        f.height.set(ch, height);
                    }
                    is.cache.put(Long.valueOf(packChunk(x, z)), ch);
                    imported++;
                }
            }
        }
        // ---- level.dat 回灌（Time/spawn；RandomSeed 记账回显） ----
        long time = -1;
        int sx = 0, sy = 0, sz = 0;
        long seed = 0;
        int streamsReplayed = 0;
        // [L-48g] 玩家坐标回灌账（Data.MCA.PlayerPos=List<Double> x3，SaveAssemble 同形）
        // [L-48k] 升级为 Data.Player 优先（0415 形，判决①）：Motion/Rotation/Health
        // 一并回灌；无 Player 件回退 PlayerPos 旧档腿（L-48g 行为逐字保留）。
        boolean hasPlayerPos = false;
        double ppx = 0, ppy = 0, ppz = 0;
        float ppYaw = 0, ppPitch = 0;
        Integer ppHealth = null;
        // [L-62] 物品栏读账（账本 §62，invLeg 消费）：Data.Player.Inventory 件表+
        // SelectedItem 快捷槽。
        java.util.List<?> ppInv = null;
        Integer ppCur = null;
        File ld = new File(dir, "level.dat");
        if (ld.isFile()) {
            NbtCodec.Root r = NbtCodec.readGz(readAll(ld));
            Map<?, ?> root = (Map<?, ?>) r.value;
            Map<?, ?> data = (Map<?, ?>) root.get("Data");
            if (data != null) {
                if (data.get("RandomSeed") != null) {
                    seed = ((Number) data.get("RandomSeed")).longValue();
                }
                if (WorldOps.worldTime != null && data.get("Time") != null) {
                    time = ((Number) data.get("Time")).longValue();
                    WorldOps.setTime(world, time);
                }
                if (WorldOps.spawnX != null && data.get("SpawnX") != null) {
                    sx = ((Number) data.get("SpawnX")).intValue();
                    sy = ((Number) data.get("SpawnY")).intValue();
                    sz = ((Number) data.get("SpawnZ")).intValue();
                    WorldOps.setSpawn(world, sx, sy, sz);
                }
                // [L-48k] Data.Player 优先读腿（0415 形，判决①）：Pos/Motion/Rotation
                // 元素 Number 双容（自家写=Double/Float，手制件 Float/Double 混形亦读）；
                // Health→ppHealth 直写账；Player 缺/Pos 形制不符=落 MCA.PlayerPos
                // 回退腿（L-48g 旧档行为零变化）。
                Object plC = data.get("Player");
                if (plC instanceof Map) {
                    Map<?, ?> pm = (Map<?, ?>) plC;
                    double[] pos = WorldOps.numTriple(pm.get("Pos"));
                    if (pos != null) {
                        ppx = pos[0];
                        ppy = pos[1];
                        ppz = pos[2];
                        hasPlayerPos = true;
                        float[] rot = WorldOps.numPair(pm.get("Rotation"));
                        if (rot != null) {
                            ppYaw = rot[0];
                            ppPitch = rot[1];
                        }
                        Object hp = pm.get("Health");
                        if (hp instanceof Number) {
                            ppHealth = Integer.valueOf(((Number) hp).intValue());
                        }
                        // [L-62] 物品栏读账（0415 键形件表；形制不符=视同无键静默）
                        Object invC = pm.get("Inventory");
                        if (invC instanceof java.util.List) {
                            ppInv = (java.util.List<?>) invC;
                        }
                        Object sel = pm.get("SelectedItem");
                        if (sel instanceof Number) {
                            ppCur = Integer.valueOf(((Number) sel).intValue());
                        }
                    }
                }
                // [L-48b] 噪声种子腿：MCA 扩展段重放（账本 §39⑩ 实施设计）——
                // 装闸前对裸 LOSG 换 Perlin 数组元素，未落盘区块再生=旧会话逐位。
                // 无 MCA 段（L-46/47 时代组装件/手工档）=静默跳过，只保记账回显。
                Object mca = data.get("MCA");
                if (mca instanceof Map) {
                    Map<?, ?> mm = (Map<?, ?>) mca;
                    // [L-48g] PlayerPos 独立读腿（SaveAssemble 同形=List<Double> x3；
                    // 手制件 List<Long> 亦 Number 兼容）：先于噪声段读，形制不符=
                    // 视同无键静默跳过（旧档零 PlayerPos=旧行为）。
                    // [L-48k] 降级为回退腿：Data.Player 优先读命中=不再覆盖。
                    Object pp = mm.get("PlayerPos");
                    if (!hasPlayerPos && pp instanceof java.util.List
                            && ((java.util.List<?>) pp).size() == 3) {
                        java.util.List<?> pl = (java.util.List<?>) pp;
                        Object ox = pl.get(0), oy = pl.get(1), oz = pl.get(2);
                        if (ox instanceof Number && oy instanceof Number && oz instanceof Number) {
                            ppx = ((Number) ox).doubleValue();
                            ppy = ((Number) oy).doubleValue();
                            ppz = ((Number) oz).doubleValue();
                            hasPlayerPos = true;
                        }
                    }
                    // 噪声段：[L-48g] 起 Streams/Mode 在位才校验重放——player-only
                    // MCA（0227 无 streams 件）=静默跳过，不炸会话。旧件（两键恒在）
                    // 校验行为逐字不变。
                    Object st = mm.get("Streams");
                    Object mode = mm.get("Mode");
                    if (st != null || mode != null) {
                        if (!"captured".equals(mode)) {
                            throw new WorldOps.Rejected("saveimport: MCA.Mode unsupported: " + mode);
                        }
                        if (!(st instanceof java.util.List)) {
                            throw new WorldOps.Rejected("saveimport: MCA.Streams missing/not a list");
                        }
                        java.util.List<?> sl = (java.util.List<?>) st;
                        long[] seeds = new long[sl.size()];
                        for (int i = 0; i < seeds.length; i++) {
                            Object e = sl.get(i);
                            if (!(e instanceof Number)) {
                                throw new WorldOps.Rejected("saveimport: MCA.Streams[" + i + "] not a number");
                            }
                            seeds[i] = ((Number) e).longValue();
                        }
                        Object org = mm.get("Origin");
                        streamsReplayed = NoiseSeed.replay(delegate, seeds,
                                org instanceof String ? (String) org : null);
                    }
                }
            }
        }
        // ---- Proxy 装闸（仅首次；mapMode=0227 无 ICPI 不装） ----
        if (!installed && !mapMode) {
            Class<?> iface = f.provider.getType();
            if (!iface.isInterface()) {
                iface = null;
                for (Class<?> c : delegate.getClass().getInterfaces()) {
                    if (hasProvideMethod(c, cc)) {
                        iface = c;
                        break;
                    }
                }
                if (iface == null) {
                    throw new WorldOps.UnsupportedOp("saveimport: ICPI interface not found on provider");
                }
            }
            is.proxy = Proxy.newProxyInstance(iface.getClassLoader(),
                    new Class<?>[]{iface}, new ProviderHandler(delegate, is.cache, cc, f));
            f.provider.set(world, is.proxy);
            importSession = is;
        }
        // [E2/E1] era 读回腿（账本 §52）：清旧登记→chunk dat Entities/TileEntities
        // 重建入双轨/登记表。先清后建=同会话重复 saveimport 幂等。失败只记账不炸主腿。
        int eraEntsRead = 0;
        int eraTilesRead = 0;
        String eraLeg = null;
        if (eraEnts != null || eraTiles != null) {
            try {
                ReimplCore.onWorldSwitch();
                ReimplContainers.onWorldSwitch();
                if (eraEnts != null) {
                    eraEntsRead = WorldOps.eraReadbackEntities(world, eraEnts);
                }
                if (eraTiles != null) {
                    eraTilesRead = ReimplContainers.readbackTiles(world, eraTiles);
                }
                eraLeg = "ok";
            } catch (Exception e) {
                String m = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                eraLeg = "failed " + m.replace('"', '\'').replace('\\', '/');
            }
        }
        // [L-48g] 玩家坐标回灌腿：排在 spawn 回灌与 Proxy 换装主腿之后——失败
        // 只记账进 detail，不得炸掉换装会话（旧档无 PlayerPos=hasPlayerPos false
        // 静默跳过）。[L-48k] 旋转/生命腿接通：Data.Player 优先读带 Rotation/Health
        // （MCA.PlayerPos 回退件=0.0F 占位同旧行为）；Health 直写 healthField
        // （sethealth 同通路，绕过治疗钳制）。invokeSetPosRot 档位二自适配
        // 5 参透传/3 参不含旋转。
        String playerLeg = null;
        if (hasPlayerPos) {
            try {
                Object p = WorldOps.worldPlayer(world);
                if (p == null) {
                    playerLeg = "skipped no-player";
                } else if (WorldOps.setPosRot == null || WorldOps.ePosX == null || WorldOps.ePosY == null || WorldOps.ePosZ == null) {
                    playerLeg = "skipped tp-face-unresolved";
                } else {
                    WorldOps.invokeSetPosRot(p, ppx, ppy, ppz, ppYaw, ppPitch);
                    if (ppHealth != null) {
                        try {
                            WorldOps.healthField(world, p).setInt(p, ppHealth.intValue());
                        } catch (Exception ignored) {
                            // health 面不可达=保持现值（坐标/旋转回灌不受连坐）
                        }
                    }
                    playerLeg = "ok";
                }
            } catch (Exception e) {
                String m = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                playerLeg = "failed " + m.replace('"', '\'').replace('\\', '/');
            }
        }
        // [L-62] 物品栏回灌腿（账本 §62，活体"物品栏未存"读侧）：Data.Player.Inventory
        // →InventoryPlayer 主/甲数组直写（整表替换=先清旧槽防旧件残留；单件形制不符=
        // 跳过计数）+SelectedItem→invCurF。独立于 playerLeg（无 Pos 亦照回）。
        // 0316+ 原生世代游戏自读 Data.Player（synthPlayer 注释面），本腿同源重写=幂等。
        String invLeg = null;
        if (ppInv != null && T.invF != null && T.invMainF != null) {
            try {
                Object p = WorldOps.worldPlayer(world);
                Object inv = p == null ? null
                        : WorldOps.declaredField(p.getClass(), T.invF).get(p);
                if (p == null) {
                    invLeg = "skipped no-player";
                } else if (inv == null) {
                    invLeg = "skipped no-inv";
                } else {
                    Object[] main = (Object[]) WorldOps.declaredField(
                            inv.getClass(), T.invMainF).get(inv);
                    Object[] armor = T.invArmorF == null ? null
                            : (Object[]) WorldOps.declaredField(
                                    inv.getClass(), T.invArmorF).get(inv);
                    if (main == null) {
                        invLeg = "skipped no-array";
                    } else {
                        java.util.Arrays.fill(main, null);
                        if (armor != null) {
                            java.util.Arrays.fill(armor, null);
                        }
                        int restored = 0;
                        int invSkipped = 0;
                        for (Object o : ppInv) {
                            if (!(o instanceof Map)) {
                                invSkipped++;
                                continue;
                            }
                            Map<?, ?> e = (Map<?, ?>) o;
                            Object slot = e.get("Slot");
                            Object iid = e.get("id");
                            Object icnt = e.get("Count");
                            Object idmg = e.get("Damage");
                            if (!(slot instanceof Number) || !(iid instanceof Number)
                                    || !(icnt instanceof Number)) {
                                invSkipped++;
                                continue;
                            }
                            int si = ((Number) slot).intValue();
                            Object stack = makeItemStack(world,
                                    ((Number) iid).intValue(), ((Number) icnt).intValue(),
                                    idmg instanceof Number ? ((Number) idmg).intValue() : 0);
                            if (stack == null) {
                                invSkipped++;
                                continue;
                            }
                            if (si >= 100 && armor != null && si - 100 < armor.length) {
                                armor[si - 100] = stack;
                                restored++;
                            } else if (si >= 0 && si < main.length) {
                                main[si] = stack;
                                restored++;
                            } else {
                                invSkipped++;
                            }
                        }
                        if (T.invCurF != null && ppCur != null) {
                            try {
                                WorldOps.declaredField(inv.getClass(), T.invCurF)
                                        .setInt(inv, ppCur.intValue());
                            } catch (Exception ignored) {
                                // 快捷槽面不可达=保持现值
                            }
                        }
                        invLeg = "ok " + restored + "/" + ppInv.size()
                                + (invSkipped == 0 ? "" : " skipped=" + invSkipped);
                    }
                }
            } catch (Exception e) {
                String m = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                invLeg = "failed " + m.replace('"', '\'').replace('\\', '/');
            }
        }
        StringBuilder sb = new StringBuilder(256);
        sb.append("{\"versionId\":\"").append(T.versionId).append('"')
                .append(",\"imported\":").append(imported)
                .append(",\"skipped\":").append(skipped)
                .append(",\"cacheSize\":").append(is == null ? 0 : is.cache.size())
                .append(",\"time\":").append(time)
                .append(",\"spawnX\":").append(sx)
                .append(",\"spawnY\":").append(sy)
                .append(",\"spawnZ\":").append(sz)
                .append(",\"randomSeed\":").append(seed)
                .append(",\"streams\":").append(streamsReplayed)
                .append(",\"proxy\":\"").append(mapMode ? "map" : (installed ? "already" : "installed")).append('"');
        if (eraLeg != null) {
            sb.append(",\"ReimplCore\":").append(eraEntsRead)
                    .append(",\"eraTiles\":").append(eraTilesRead)
                    .append(",\"era\":\"").append(eraLeg).append('"');
        }
        if (invLeg != null) {
            sb.append(",\"inv\":\"").append(invLeg).append('"');
        }
        if (playerLeg != null) {
            sb.append(",\"player\":\"").append(playerLeg).append('"');
        }
        if (!bad.isEmpty()) {
            sb.append(",\"bad\":[");
            for (int i = 0; i < bad.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append('"').append(bad.get(i)).append('"');
            }
            sb.append(']');
        }
        sb.append('}');
        return sb.toString();
    }

    /** 散件 .dat → Level compound（结构错位/缺 Level=返回 null 响亮计数，不炸会话）。 */
    private static Map<String, Object> readChunkDat(File cf) {
        try {
            NbtCodec.Root r = NbtCodec.readGz(readAll(cf));
            Object v = r.value;
            if (!(v instanceof Map)) {
                return null;
            }
            Object lvl = ((Map<?, ?>) v).get("Level");
            return lvl instanceof Map ? (Map<String, Object>) lvl : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static Object nibFrom(Constructor<?> nibCtor, SaveFace f, byte[] src,
            String nm, String key) throws Exception {
        if (src.length != 16384) {
            throw new WorldOps.Rejected("saveimport: " + nm + " " + key + " len " + src.length + " != 16384");
        }
        Object nib = nibCtor.newInstance(Integer.valueOf(32768)); // e.c(int size)，内部 byte[size/2]
        f.nibble.set(nib, src);
        return nib;
    }

    /** 接口含 (II)→Chunk 法=ICPI 判据（provider 字段类型非接口时的回退定位）。 */
    private static boolean hasProvideMethod(Class<?> iface, Class<?> chunkCls) {
        for (Method m : iface.getMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && p[0] == int.class && p[1] == int.class && m.getReturnType() == chunkCls) {
                return true;
            }
        }
        return false;
    }

    /** [L-47] Proxy(ICPI) handler：b(II) 缓存优先，a(II)Z 命中或委托，余腿纯委托。
     *  [L-48a] miss 委托前加驱逐保留腿（retainEvicted），环数组账面见 SaveFace。 */
    private static final class ProviderHandler implements InvocationHandler {
        private final Object delegate;
        private final Map<Long, Object> cache;
        private final Class<?> chunkCls;
        private final SaveFace face; // [L-48a] 驱逐保留所需反射面（chunkArray/posX/posZ/五数组）

        ProviderHandler(Object delegate, Map<Long, Object> cache, Class<?> chunkCls, SaveFace face) {
            this.delegate = delegate;
            this.cache = cache;
            this.chunkCls = chunkCls;
            this.face = face;
        }

        public Object invoke(Object proxy, Method m, Object[] args) throws Throwable {
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && p[0] == int.class && p[1] == int.class) {
                int x = ((Integer) args[0]).intValue();
                int z = ((Integer) args[1]).intValue();
                Long pk = Long.valueOf(packChunk(x, z));
                if (m.getReturnType() == chunkCls) {
                    Object c = cache.get(pk);
                    if (c != null) {
                        return c;
                    }
                    retainEvicted(x, z); // [L-48a] 委托=LOSG 就地覆盖 slot，先抓旧脏件
                    Object r = call(m, args);
                    if (r != null) {
                        cache.put(pk, r);
                    }
                    return r;
                }
                if (m.getReturnType() == boolean.class) {
                    if (cache.containsKey(pk)) {
                        return Boolean.TRUE;
                    }
                    return call(m, args);
                }
            }
            return call(m, args);
        }

        /** [L-48a] 驱逐保留：委托生成/加载会覆盖 slot=(x&31)|((z&31)<<5) 的旧件。
         *  旧件≠本次目标 且 ∈DIRTY_CHUNKS 且未缓存未保留 → 五数组引用接管入 RETAINED
         *  （旧件脱钩后唯一持有者=本快照，零拷贝）。反射异常响亮外溢=宁可 op ERROR
         *  不静默丢件（此腿在 op 执行期同线程，无 tick 内新异常面扩大：委托本就抛）。 */
        private void retainEvicted(int x, int z) throws Exception {
            SaveFace f = face;
            if (f == null || f.chunkArray == null) {
                return; // 0227 map 腿=另批（saveimport 已 require chunkArrayF）
            }
            Object[] arr = (Object[]) f.chunkArray.get(delegate);
            int slot = (x & 31) | ((z & 31) << 5);
            if (arr == null || slot < 0 || slot >= arr.length) {
                return;
            }
            Object old = arr[slot];
            if (old == null) {
                return;
            }
            int ox = f.posX.getInt(old);
            int oz = f.posZ.getInt(old);
            long opk = packChunk(ox, oz);
            Long key = Long.valueOf(opk);
            if (opk == packChunk(x, z) || cache.containsKey(key) || RETAINED.containsKey(key)) {
                return; // 同件重取/已缓存/已保留=无损
            }
            if (!DIRTY_CHUNKS.contains(key)) {
                return; // 未改件=48b 噪声腿再生，不占内存
            }
            retainSnapshot(f, old, ox, oz);
        }

        /** 委托腿：era ICPI 可能包私有（l47si1 教训=public 成员≠类可访问），
         *  按实现类解析 public 法+setAccessible 再调。 */
        private Object call(Method m, Object[] args) throws Throwable {
            Method dm = delegate.getClass().getMethod(m.getName(), m.getParameterTypes());
            dm.setAccessible(true);
            try {
                return dm.invoke(delegate, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }

    private static byte[] readAll(File f) throws java.io.IOException {
        java.io.InputStream in = new java.io.FileInputStream(f);
        try {
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream((int) f.length());
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
            }
            return bo.toByteArray();
        } finally {
            in.close();
        }
    }

    /** [L-46] byte[] → RLE `val:count|`（无符号值，ChunkExport.rle 同形）。 */
    private static void appendRleBytes(StringBuilder sb, String key, byte[] arr) {
        sb.append(",\"").append(key).append("\":\"");
        int run = -1, len = 0;
        boolean started = false;
        for (int i = 0; i < arr.length; i++) {
            int v = arr[i] & 0xFF;
            if (v == run) {
                len++;
            } else {
                if (len > 0) {
                    if (started) {
                        sb.append('|');
                    }
                    sb.append(run).append(':').append(len);
                    started = true;
                }
                run = v;
                len = 1;
            }
        }
        if (len > 0) {
            if (started) {
                sb.append('|');
            }
            sb.append(run).append(':').append(len);
        }
        sb.append('"');
    }

    /** [L-46] NibbleArray 内 byte[] → 展开 RLE（idx 偶低奇高，ChunkExport.nibble 同公式）。 */
    private static void appendRleNibble(StringBuilder sb, String key, byte[] arr) {
        sb.append(",\"").append(key).append("\":\"");
        int total = arr.length << 1;
        int run = -1, len = 0;
        boolean started = false;
        for (int i = 0; i < total; i++) {
            int b = arr[i >> 1] & 0xFF;
            int v = (i & 1) == 0 ? b & 0x0F : (b >> 4) & 0x0F;
            if (v == run) {
                len++;
            } else {
                if (len > 0) {
                    if (started) {
                        sb.append('|');
                    }
                    sb.append(run).append(':').append(len);
                    started = true;
                }
                run = v;
                len = 1;
            }
        }
        if (len > 0) {
            if (started) {
                sb.append('|');
            }
            sb.append(run).append(':').append(len);
        }
        sb.append('"');
    }

    /** [L-46] byte[] → 无符号整数数组（ChunkExport heightMap 同形）。 */
    private static void appendByteArray(StringBuilder sb, String key, byte[] arr) {
        sb.append(",\"").append(key).append("\":[");
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(arr[i] & 0xFF);
        }
        sb.append(']');
    }

    // ---- 公开门面（WorldOps / CommandChannel / GuiHijack 消费） ----

    /** [L-46] setBlock 脏账单刀（WorldOps.setBlock 写腿调用，块坐标 >>>4 入 chunk 账）。 */
    public static void markDirty(int x, int z) {
        DIRTY_CHUNKS.add(Long.valueOf(((long) (x >>> 4) << 32) | (z >>> 4 & 0xFFFFFFFFL)));
    }

    /** [L-60d] 换世界/跨代清账（WorldOps.resolve 调用）：脏集/保留账/反射面/Proxy 会话随世界走。 */
    public static void onWorldSwitch() {
        saveFace = null;
        DIRTY_CHUNKS.clear();
        RETAINED.clear();
        importSession = null;
    }

    /** provider 真身（Proxy 解回 delegate，getinfo 噪声腿消费；仅游戏线程）。 */
    public static Object providerFor(Object world) throws Exception {
        SaveFace f = saveFace(world);
        Object prov = f.provider.get(world);
        ImportSession is = importSession;
        if (is != null && prov == is.proxy) {
            prov = is.delegate;
        }
        return prov;
    }
}
