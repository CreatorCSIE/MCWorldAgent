package com.mcworldagent.agent.modules.earlyinfdev;

import java.util.HashMap;
import java.util.Map;

/** [L-60 split] ReimplSpawn: resurrected-entity spawn face (TEXTURES/SIZES tables + setupResurrected manual setters). Extracted verbatim from ReimplCore, behavior-neutral (ledger 60). */
public final class ReimplSpawn {
    private ReimplSpawn() {
    }

    // ---- spawn 面手置（账本 §52，判决=复活件构造器四指令壳，叶类体内置值全失） ----

    /** kind→/mob/*.png（0227/0313 jar 资源清单实锤；giant 不覆写——0313 树
     *  EntityGiantZombie 体空+RenderGiantZombie 无 getTexture 覆写=原生吃
     *  EntityLiving 默认 /char.png，zombie 皮系臆造，2026-12-05 用户核对判决）。 */
    private static final Map<String, String> TEXTURES = new HashMap<String, String>();
    /** kind→setSize(width,height)（boundingBox 零尺寸=renderEntities 距离阈 0 不渲染，必置）。 */
    private static final Map<String, float[]> SIZES = new HashMap<String, float[]>();
    static {
        TEXTURES.put("zombie", "/mob/zombie.png");
        TEXTURES.put("skeleton", "/mob/skeleton.png");
        TEXTURES.put("creeper", "/mob/creeper.png");
        TEXTURES.put("spider", "/mob/spider.png");
        TEXTURES.put("pig", "/mob/pig.png");
        TEXTURES.put("sheep", "/mob/sheep.png");
        SIZES.put("zombie", new float[]{0.6f, 1.8f});
        SIZES.put("skeleton", new float[]{0.6f, 1.8f});
        SIZES.put("creeper", new float[]{0.6f, 1.8f});
        SIZES.put("giant", new float[]{0.6f, 1.8f});
        SIZES.put("spider", new float[]{1.4f, 0.9f});
        SIZES.put("pig", new float[]{0.9f, 0.9f});
        SIZES.put("sheep", new float[]{0.9f, 1.3f});
    }

    /**
     * 复活件 spawn 手置：texture 覆写 + setSize（tnt 构造器活=自带尺寸/纹理，跳过）。
     * 失败响亮（槽 null/反射 miss=UNSUPPORTED，宁炸不静默错形）。
     */
    public static void setupResurrected(Object world, String kind, Object e) throws Exception {
        ReimplCore.resolve(world);
        // [§52 修复批三·苦力怕腿] 原版 fuseDuration 声明未赋值=0 → c() 除以 (0-2)
        // 恒负 → getColorMultiplier 每帧翻转=白闪抖动，且 timeSinceIgnited 永不相等
        // =永不爆炸（era bug 实锤，非 tick 问题）。手置 30=恢复 swell 正向插值+
        // 起爆 30 tick 后 setEntityDead（era 无爆炸伤害面，死亡即消失）。
        if ("creeper".equals(kind) && ReimplCore.creeperFuseFld != null) {
            ReimplCore.creeperFuseFld.setInt(e, Integer.valueOf(30));
        }
        float[] wh = SIZES.get(kind);
        if (wh != null) {
            ReimplCore.eSetSize.invoke(e, Float.valueOf(wh[0]), Float.valueOf(wh[1]));
            String tex = TEXTURES.get(kind);
            if (tex != null) {
                ReimplCore.eTexture.set(e, tex);
            }
        }
    }
}
