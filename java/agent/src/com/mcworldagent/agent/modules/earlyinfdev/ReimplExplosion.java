package com.mcworldagent.agent.modules.earlyinfdev;

import com.mcworldagent.agent.MCAHooks;
import com.mcworldagent.agent.WorldOps;
import java.util.List;

/** [L-60 split] ReimplExplosion: block-drop face + 0320-port explosion algorithm + helpers (intoWorld/pack/density). Extracted verbatim from ReimplCore, behavior-neutral (ledger 60). */
public final class ReimplExplosion {
    private ReimplExplosion() {
    }

    /** 破坏掉落注入体（Transformers.ReplaceMV BLOCK_DROP）：原体型制逐字复刻
     *  （0313 树 Block L246-264：quantityDropped→rand≤1 门→idDropped→偏移 0.15..0.85
     *  →delay=10）+ 补 era 缺的入世界腿=register 双轨。调用点 sendBlockRemoved 先删块
     *  =出生点空腔，物理自落贴地。失败静默响亮日志（不炸挖掘链）。 */
    public static void blockDrop(Object block, Object world, int x, int y, int z, int meta) {
        blockDropCore(block, world, x, y, z, meta, 1.0F);
    }

    /** [0320 dropBlockAsItemWithChance 形制] chance 门=爆炸 0.3F/挖掘 1.0F。
     *  返回=成事入世件数（explode dropped 计数源，双轨/原生两式同语义）。 */
    private static int blockDropCore(Object block, Object world, int x, int y, int z,
            int meta, float chance) {
        int count = 0;
        try {
            ReimplCore.resolve(world);
            if (ReimplCore.blockQtyMth == null || ReimplCore.eiCtor == null) {
                return 0; // 槽缺位=本面不承载（非 era 版本恒不触发=钩未织）
            }
            java.util.Random rnd = (java.util.Random) ReimplCore.worldRandFld.get(world);
            int n = ((Integer) ReimplCore.blockQtyMth.invoke(block, rnd)).intValue();
            for (int i = 0; i < n; i++) {
                if (rnd.nextFloat() <= chance) {
                    int id = ((Integer) ReimplCore.blockIdMth.invoke(block, Integer.valueOf(meta), rnd))
                            .intValue();
                    if (id > 0) {
                        float f10 = rnd.nextFloat() * 0.7F + 0.15F;
                        float f11 = rnd.nextFloat() * 0.7F + 0.15F;
                        float f12 = rnd.nextFloat() * 0.7F + 0.15F;
                        Object stack = ReimplCore.isCtor.newInstance(Integer.valueOf(id), Integer.valueOf(1));
                        Object ent = ReimplCore.eiCtor.newInstance(world,
                                Double.valueOf(x + f10), Double.valueOf(y + f11),
                                Double.valueOf(z + f12), stack);
                        ReimplCore.eiDelayFld.setInt(ent, Integer.valueOf(10));
                        intoWorld(world, ent);
                        count++;
                    }
                }
            }
        } catch (Throwable t) {
            MCAHooks.log("ERA_BLOCK_DROP_FAIL " + ReimplCore.unwrap(t));
        }
        return count;
    }

    /** [§52 修复批三·0316 接入] 入世分派：era=双轨 ReimplCore.register（ReimplCore.REG+网格镜像），
     *  原生世代（无 EntityMap）=spawnEntityInWorld（入列即活，主循环自 tick/渲染）。 */
    private static void intoWorld(Object world, Object e) throws Exception {
        if (ReimplCore.worldMapF != null) {
            ReimplCore.register(world, e);
        } else {
            ReimplCore.spawnEntM.invoke(world, e);
        }
    }

    /** era 爆炸（WorldOps.explode 分派，0227/0313 无 createExplosion=agent 复刻）：
     *  [§52 修复批三·爆炸腿 v2=0320 移植] 0320 World.createExplosion(Entity,DDDF)V
     *  全算法（树 L588-716 实锤，0313 无该方法=agent 复刻）：16³ 壳层射线采样×
     *  方块抗性衰减（Block.resistance/5.0F，0320 公式）→ HashSet 命中位；
     *  REG+player 伤害（(1-t)×getBlockDensity 射线密度→attackEntityFrom+击退）；
     *  逆序逐位 "explode"中点+"smoke"点粒子（0.5/(d/p+0.1)×(rand²+0.3) 速度）+
     *  30% 掉落（0320 dropBlockAsItemWithChance 门）+ setBlock 0。
     *  ChunkPosition 类 0313 缺=long 打包替代；onBlockDestroyedByExplosion 缺=TNT
     *  链爆无（era 现状）。0227 无 playSoundEffect/metadata=槽 null 门控降级。
     *  y 门=writeYMax 光照冻结（L-42）+y≥1 保底。 */
    public static String explode(Object world, int x, int y, int z, int size) throws Exception {
        ReimplCore.resolve(world);
        if (ReimplCore.worldParticleMth == null || ReimplCore.eraSetBlockMth == null) {
            throw new WorldOps.UnsupportedOp("era-explode face absent for " + ReimplCore.T.versionId);
        }
        if (ReimplCore.placeGetBlockM == null) {
            ReimplCore.placeGetBlockM = world.getClass().getMethod(ReimplCore.T.placeGetBlockIdM,
                    int.class, int.class, int.class);
        }
        java.util.Random rnd = (java.util.Random) ReimplCore.worldRandFld.get(world);
        double cx = x + 0.5;
        double cy = y + 0.5;
        double cz = z + 0.5;
        float power = size < 1 ? 1.0F : (float) size;
        int yMax = ReimplCore.T.writeYMax == null ? Integer.MAX_VALUE : ReimplCore.T.writeYMax.intValue();
        // 1) 声（0320 L596；0227 无定址声=退 player 锚 playSoundAtEntity）
        float pitch = (1.0F + (rnd.nextFloat() - rnd.nextFloat()) * 0.2F) * 0.7F;
        if (ReimplCore.worldSoundPosMth != null) {
            ReimplCore.worldSoundPosMth.invoke(world, Double.valueOf(cx), Double.valueOf(cy),
                    Double.valueOf(cz), "random.explode", Float.valueOf(4.0F),
                    Float.valueOf(pitch));
        } else {
            Object pl0 = WorldOps.worldPlayer(world);
            if (pl0 != null && ReimplCore.worldSoundMth != null) {
                ReimplCore.worldSoundMth.invoke(world, pl0, "random.explode", Float.valueOf(4.0F),
                        Float.valueOf(pitch));
            }
        }
        // 2) 射线采样（0320 L605-640：16³ 壳层 98 向，步进 0.3，抗性衰减）
        java.util.HashSet<Long> hit = new java.util.HashSet<Long>();
        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                for (int k = 0; k < 16; k++) {
                    if (i != 0 && i != 15 && j != 0 && j != 15 && k != 0 && k != 15) {
                        continue;
                    }
                    double vx = i / 15.0 * 2.0 - 1.0;
                    double vy = j / 15.0 * 2.0 - 1.0;
                    double vz = k / 15.0 * 2.0 - 1.0;
                    double vn = Math.sqrt(vx * vx + vy * vy + vz * vz);
                    vx /= vn;
                    vy /= vn;
                    vz /= vn;
                    float f31 = power * (0.7F + rnd.nextFloat() * 0.6F);
                    double sx = cx;
                    double sy = cy;
                    double sz = cz;
                    while (f31 > 0.0F) {
                        int bx = (int) sx;
                        int by = (int) sy;
                        int bz = (int) sz;
                        int bid = ((Integer) ReimplCore.placeGetBlockM.invoke(world, Integer.valueOf(bx),
                                Integer.valueOf(by), Integer.valueOf(bz))).intValue();
                        if (bid > 0) {
                            float resist = 0.1F;
                            if (ReimplCore.blocksArr != null && bid < ReimplCore.blocksArr.length
                                    && ReimplCore.blocksArr[bid] != null && ReimplCore.blockResistFld != null) {
                                resist = ReimplCore.blockResistFld.getFloat(ReimplCore.blocksArr[bid]) / 5.0F;
                            }
                            f31 -= (resist + 0.3F) * 0.3F;
                        }
                        if (f31 > 0.0F) {
                            hit.add(Long.valueOf(packPos(bx, by, bz)));
                        }
                        sx += vx * 0.3;
                        sy += vy * 0.3;
                        sz += vz * 0.3;
                        // [0320 L620 循环头] f31 每步无条件 -=0.225（=0.75×0.3 基础衰减，
                        // 抗性减是叠加项）——漏移植=空气射线死循环（活测泵卡实锤）。
                        f31 -= 0.22500001F;
                    }
                }
            }
        }
        // 3) 实体伤害+击退（0320 L642-677：范围=2×power 盒；密度=射线透射率；
        //    伤=(d²+d)/2×8×power+1。目标源=REG+player——0313 World 无
        //    getCollidingEntities 腿=实体全在 agent 权威表，等价覆盖。
        //    [0316 接入] 无 EntityMap 世代=目标源改 loadedEntityList（原生列已含
        //    player，contains 去重防双伤）；快照复制防原生循环并发摘除 CME。）
        double p2 = power * 2.0;
        java.util.ArrayList<Object> targets = new java.util.ArrayList<Object>();
        if (ReimplCore.worldMapF != null) {
            targets.addAll(ReimplCore.list(world));
        } else if (ReimplCore.entListM != null) {
            Object nl = ReimplCore.entListM.invoke(world);
            if (nl instanceof java.util.List) {
                targets.addAll((java.util.List<?>) nl);
            }
        }
        Object pl = WorldOps.worldPlayer(world);
        if (pl != null && ReimplCore.entAttackMth != null && !targets.contains(pl)) {
            targets.add(pl);
        }
        int hurt = 0;
        if (ReimplCore.entAttackMth != null) {
            for (Object e : targets) {
                double dx = ReimplCore.ePosX.getDouble(e) - cx;
                double dy = ReimplCore.ePosY.getDouble(e) - cy;
                double dz = ReimplCore.ePosZ.getDouble(e) - cz;
                double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                double t = d / p2;
                if (t > 1.0 || d < 1.0E-4) {
                    continue;
                }
                double dens = blockDensity(world, cx, cy, cz, e);
                double d65 = (1.0 - t) * dens;
                int dmg = (int) ((d65 * d65 + d65) / 2.0 * 8.0 * power + 1.0);
                if (dmg > 0 && Boolean.TRUE.equals(ReimplCore.entAttackMth.invoke(e, null,
                        Integer.valueOf(dmg)))) {
                    hurt++;
                }
                ReimplCore.eMotXFld.setDouble(e, Double.valueOf(ReimplCore.eMotXFld.getDouble(e) + dx / d * d65));
                ReimplCore.eMotYFld.setDouble(e, Double.valueOf(ReimplCore.eMotYFld.getDouble(e) + dy / d * d65));
                ReimplCore.eMotZFld.setDouble(e, Double.valueOf(ReimplCore.eMotZFld.getDouble(e) + dz / d * d65));
            }
        }
        // 4) 粒子+清块+30% 掉落（0320 L679-714 逆序）
        java.util.ArrayList<Long> ordered = new java.util.ArrayList<Long>(hit);
        int removed = 0;
        int dropped = 0;
        for (int i = ordered.size() - 1; i >= 0; i--) {
            long p = ordered.get(i).longValue();
            int bx = unpackX(p);
            int by = unpackY(p);
            int bz = unpackZ(p);
            if (by < 1 || by > yMax) {
                continue;
            }
            double d36 = bx + rnd.nextFloat();
            double d38 = by + rnd.nextFloat();
            double d82 = bz + rnd.nextFloat();
            double ux = d36 - cx;
            double uy = d38 - cy;
            double uz = d82 - cz;
            double un = Math.sqrt(ux * ux + uy * uy + uz * uz);
            ux /= un;
            uy /= un;
            uz /= un;
            double d50 = 0.5 / (un / p2 + 0.1) * (rnd.nextFloat() * rnd.nextFloat() + 0.3);
            ux *= d50;
            uy *= d50;
            uz *= d50;
            ReimplCore.worldParticleMth.invoke(world, "explode",
                    Double.valueOf((d36 + cx) / 2.0), Double.valueOf((d38 + cy) / 2.0),
                    Double.valueOf((d82 + cz) / 2.0),
                    Double.valueOf(ux), Double.valueOf(uy), Double.valueOf(uz));
            ReimplCore.worldParticleMth.invoke(world, "smoke",
                    Double.valueOf(d36), Double.valueOf(d38), Double.valueOf(d82),
                    Double.valueOf(ux), Double.valueOf(uy), Double.valueOf(uz));
            int id = ((Integer) ReimplCore.placeGetBlockM.invoke(world, Integer.valueOf(bx),
                    Integer.valueOf(by), Integer.valueOf(bz))).intValue();
            if (id > 0) {
                int meta = ReimplCore.worldMetaGetMth == null ? 0
                        : ((Integer) ReimplCore.worldMetaGetMth.invoke(world, Integer.valueOf(bx),
                                Integer.valueOf(by), Integer.valueOf(bz))).intValue();
                if (ReimplCore.blocksArr != null && id < ReimplCore.blocksArr.length && ReimplCore.blocksArr[id] != null) {
                    dropped += blockDropCore(ReimplCore.blocksArr[id], world, bx, by, bz, meta, 0.3F);
                }
                if (Boolean.TRUE.equals(ReimplCore.eraSetBlockMth.invoke(world, Integer.valueOf(bx),
                        Integer.valueOf(by), Integer.valueOf(bz), Integer.valueOf(0)))) {
                    removed++;
                }
            }
        }
        return "exploded (0320-port) at " + x + "," + y + "," + z + " power=" + power
                + " removed=" + removed + " dropped=" + dropped + " hurt=" + hurt;
    }

    private static long packPos(int x, int y, int z) {
        return ((long) (x + 2048) << 24) | ((long) (y + 2048) << 12) | (long) (z + 2048);
    }

    private static int unpackX(long p) {
        return (int) (p >> 24) - 2048;
    }

    private static int unpackY(long p) {
        return (int) (p >> 12 & 4095L) - 2048;
    }

    private static int unpackZ(long p) {
        return (int) (p & 4095L) - 2048;
    }

    /** [0320 getBlockDensity L718-740] 实体盒网格采样→中心 rayTraceBlocks 透射率。 */
    private static double blockDensity(Object world, double cx, double cy, double cz,
            Object e) throws Exception {
        if (ReimplCore.rayTraceMth == null || ReimplCore.vecCtor == null) {
            return 1.0; // 无射线腿=全透射（0227 兜底）
        }
        Object box = ReimplCore.eBox.get(e);
        if (box == null) {
            return 1.0;
        }
        double mnx = ReimplCore.bMinX.getDouble(box);
        double mny = ReimplCore.bMinY.getDouble(box);
        double mnz = ReimplCore.bMinZ.getDouble(box);
        double d3 = 1.0 / ((ReimplCore.bMaxX.getDouble(box) - mnx) * 2.0 + 1.0);
        double d5 = 1.0 / ((ReimplCore.bMaxY.getDouble(box) - mny) * 2.0 + 1.0);
        double d7 = 1.0 / ((ReimplCore.bMaxZ.getDouble(box) - mnz) * 2.0 + 1.0);
        int ok = 0;
        int tot = 0;
        Object center = ReimplCore.vecCtor.newInstance(Double.valueOf(cx), Double.valueOf(cy),
                Double.valueOf(cz));
        for (float f11 = 0.0F; f11 <= 1.0F; f11 = (float) ((double) f11 + d3)) {
            for (float f12 = 0.0F; f12 <= 1.0F; f12 = (float) ((double) f12 + d5)) {
                for (float f13 = 0.0F; f13 <= 1.0F; f13 = (float) ((double) f13 + d7)) {
                    Object v = ReimplCore.vecCtor.newInstance(
                            Double.valueOf(mnx + (ReimplCore.bMaxX.getDouble(box) - mnx) * f11),
                            Double.valueOf(mny + (ReimplCore.bMaxY.getDouble(box) - mny) * f12),
                            Double.valueOf(mnz + (ReimplCore.bMaxZ.getDouble(box) - mnz) * f13));
                    if (ReimplCore.rayTraceMth.invoke(world, v, center) == null) {
                        ok++;
                    }
                    tot++;
                }
            }
        }
        return tot == 0 ? 1.0 : (double) ok / (double) tot;
    }

    /** [§52 Q 丢弃腿] EntityPlayer.dropPlayerItemWithRandomChoice REPLACE 注入体：
     *  原体型制逐字复刻（0313 树 L116-129：EntityItem@posY-0.3、delay=40、抛掷动量
     *  =朝向三角算+世界 rand 抖；z2 随机位原版体未消费=忽略）+ 补入世界腿=register
     *  双轨。Q 键（Minecraft L710 decrStackSize 单件）与 GuiContainer 拖出丢弃
     *  （dropPlayerItem→本 final 法）全汇此点=单刀全覆盖。 */
    public static void playerDrop(Object ep, Object stack, boolean z) {
        try {
            if (stack == null) {
                return;
            }
            Object world = MCAHooks.capturedWorld;
            if (world == null) {
                return;
            }
            ReimplCore.resolve(world);
            if (ReimplCore.eiCtor == null) {
                return;
            }
            Object ent = ReimplCore.eiCtor.newInstance(world,
                    Double.valueOf(ReimplCore.ePosX.getDouble(ep)),
                    Double.valueOf(ReimplCore.ePosY.getDouble(ep) - 0.3),
                    Double.valueOf(ReimplCore.ePosZ.getDouble(ep)), stack);
            ReimplCore.eiDelayFld.setInt(ent, Integer.valueOf(40));
            java.util.Random rnd = (java.util.Random) ReimplCore.worldRandFld.get(world);
            double yawRad = ReimplCore.eYawFld.getFloat(ep) * Math.PI / 180.0;
            double pitchRad = ReimplCore.ePitchFld.getFloat(ep) * Math.PI / 180.0;
            double mx = -Math.sin(yawRad) * Math.cos(pitchRad) * 0.3;
            double my = -Math.sin(pitchRad) * 0.3 + 0.1;
            double mz = Math.cos(yawRad) * Math.cos(pitchRad) * 0.3;
            float f3 = rnd.nextFloat() * (float) Math.PI * 2.0F;
            float f5 = 0.02F * rnd.nextFloat();
            mx += Math.cos(f3) * f5;
            my += (rnd.nextFloat() - rnd.nextFloat()) * 0.1F;
            mz += Math.sin(f3) * f5;
            ReimplCore.eMotXFld.setDouble(ent, Double.valueOf(mx));
            ReimplCore.eMotYFld.setDouble(ent, Double.valueOf(my));
            ReimplCore.eMotZFld.setDouble(ent, Double.valueOf(mz));
            ReimplCore.register(world, ent);
        } catch (Throwable t) {
            MCAHooks.log("ERA_PLAYER_DROP_FAIL " + ReimplCore.unwrap(t));
        }
    }
}
