package com.mcworldagent.agent.modules.earlyindev;

import com.mcworldagent.agent.MCWorldAgent;
import com.mcworldagent.agent.VersionRegistry;
import com.mcworldagent.agent.VersionTable;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * [IsoFix 批（账本 §126）] Indev 0130/0223 等轴截图（F7 grabLargeScreenshot）
 * 渲染缺陷修复模块——整合 CreatorCSIE/Indev-Isometric-Fix 补丁件（transform 期
 * 整类字节替换，禁改 jar：保 SHA1 对榫+三态纪律，摘 agent=纯原版）。
 * 补丁成因（fix 仓库 README 判决）：0130=updateRenderers 距离限流只画 FOV 附近
 * 区块+缺 terrain.png 绑定纹理泄漏；0223=遮挡查询跨 tile 覆盖 isVisible+同距离
 * 限流。替换面：
 * - in-20100130: net/minecraft/client/a/b (RenderGlobal) + a/d (EntityRenderer)
 * - in-20100223: net/minecraft/client/a/b (RenderGlobal) + a/e (EntityRenderer)
 * 白名单=versionId 精确对榫（registry 件 jarSha1 已在 VersionResolver 激活腿钉）；
 * 两件的钩组（client/d、a/a/a、LevelGenerator、GuiIngame）与替换类零交集，
 * 替换腿置于 HookTargets 分派前不影响任何既有织入。
 * 资源布局：jar 内 /isofix/<versionId>/<class内部名>.class（build.ps1 从
 * java\agent\resources\isofix 拷贝）；资源缺失=ISOFIX-RESOURCE-MISS 响亮回退
 * 原字节（宁缺勿错染）。disable=ISOFIX 可整面关闭。
 */
public final class IsoFix {

    private IsoFix() {
    }

    /** 白名单：versionId → 替换类内部名清单。 */
    private static final Map<String, String[]> WHITELIST = new HashMap<String, String[]>();
    static {
        WHITELIST.put("in-20100130", new String[]{
                "net/minecraft/client/a/b", "net/minecraft/client/a/d"});
        WHITELIST.put("in-20100223", new String[]{
                "net/minecraft/client/a/b", "net/minecraft/client/a/e"});
    }

    /** [F7 普查批 §130] 补丁别名：0129-2332 host(a.d)+RenderGlobal(a.b) 类级 MD5
     *  与 0130 原件**字节全等**（tmp\f7survey MD5+签名双对榫终审）→复用 0130 补丁件。
     *  其余 DIFF 件禁入此表（逐版另造留账，戒律 2.2-5）。 */
    private static final Map<String, String> PATCH_ALIAS = new HashMap<String, String>();
    static {
        PATCH_ALIAS.put("in-20100129-2332", "in-20100130");
    }

    private static String anchor(String versionId) {
        String a = PATCH_ALIAS.get(versionId);
        return a != null ? a : versionId;
    }

    /** 本批补丁件 SHA1 钉档（源=tmp\hudfix\iiso clone，对榫门见 IsoFixTest）。 */
    public static final Map<String, String> PATCH_SHA1 = new HashMap<String, String>();
    static {
        PATCH_SHA1.put("in-20100130|net/minecraft/client/a/b",
                "2c7d4c1d53199042ce3c438f30abed337c9ac378");
        PATCH_SHA1.put("in-20100130|net/minecraft/client/a/d",
                "0618fa1bc2a04b65b5782f45ab5ec628eeca9657");
        PATCH_SHA1.put("in-20100223|net/minecraft/client/a/b",
                "3b5cca16b303590688a12f22bdf5188ff07b5f71");
        PATCH_SHA1.put("in-20100223|net/minecraft/client/a/e",
                "cba6ce828c3fb025baf4d4b87cfe72e129ec8f54");
    }

    /** className → 补丁字节缓存（一次性装载；MISS 也缓存空数组防逐类重试）。 */
    private static final Map<String, byte[]> cache = new HashMap<String, byte[]>();

    /** className 是否在当前激活件的替换白名单内。 */
    public static boolean whitelisted(String className) {
        VersionTable t = VersionRegistry.current();
        return t != null && match(anchor(t.versionId), className) != null;
    }

    /**
     * transform 腿：命中白名单且资源在位 → 返回补丁字节；否则 null=原流程。
     * disable=ISOFIX 整面关闭由 Transformers 调用点判（agent 包内字段）。
     */
    public static synchronized byte[] replacement(String className) {
        VersionTable t = VersionRegistry.current();
        if (t == null) {
            return null;
        }
        if (match(anchor(t.versionId), className) == null) {
            return null;
        }
        String key = t.versionId + "|" + className;
        byte[] b = cache.get(key);
        if (b != null) {
            return b.length == 0 ? null : b;
        }
        b = load("/isofix/" + anchor(t.versionId) + "/" + className + ".class");
        cache.put(key, b);
        if (b.length == 0) {
            com.mcworldagent.agent.MCAHooks.log("ISOFIX-RESOURCE-MISS " + key);
            return null;
        }
        return b;
    }

    private static String[] match(String versionId, String className) {
        String[] classes = WHITELIST.get(versionId);
        if (classes == null) {
            return null;
        }
        for (String c : classes) {
            if (c.equals(className)) {
                return classes;
            }
        }
        return null;
    }

    private static byte[] load(String path) {
        InputStream in = IsoFix.class.getResourceAsStream(path);
        if (in == null) {
            return new byte[0];
        }
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } catch (Throwable t) {
            return new byte[0];
        } finally {
            try {
                in.close();
            } catch (Throwable ignore) {
            }
        }
    }
}
