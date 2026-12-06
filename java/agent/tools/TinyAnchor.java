// [全覆盖批产 2026-11-28] TinyAnchor：tiny 映射直建锚产线（b1.9-pre 带判决产物）。
// 背景=b1.9-pre 系六件实测逐版独立混淆映射（pre2 锚形态 javap 探针全 False），
// SlotVerify 字母继承路径整带不可用；而 minecraft-verification-analysis 在库逐版
// client.tiny（c\tobf\tdeobf 类行 + 缩进 f/m 成员行，desc=混淆形）+反混淆源
// =机械建锚原料。tiny 覆盖=Pre-classic~Beta1.9-pre5 几乎全带，本工具=后续
// Alpha/Infdev 带通用产线。
// 两模式：
//   genspec <基准锚JSON> <基准tiny> <出specJSON>
//     =基准锚字母逐槽反查 tiny 得 deobf 语义（类+成员+**deobf 形 desc**），出可携规格。
//     SLOT_TABLE 的 obf desc 模式（含 * 通配与 {槽名} 占位=基准锚类槽字母内插）
//     仅用于基准侧反查消歧（World 同名 a 五形重载面）。
//   anchor <specJSON> <目标tiny> <目标jar> <新版ID> <出草稿锚JSON>
//     =spec 逐槽在目标 tiny 正查（deobf 类/成员/deobf desc→混淆形，类型经目标 tiny
//     类表转换）+实 jar ASM 存在性/形制核验，出 mca-fingerprint-v1 草稿锚 +
//     PASS/MISS/AMBIG/DRIFT 报告。MISS/歧义槽草稿置 null。
// 纪律：tiny 字段面≠真 jar——一切以实 jar 核验为准（假绿教训三案同源纪律）；
// desc 漂移（如 setMetaSilentM Z→V）采纳 tiny+jar 实形并标 DRIFT。
package mca.tools;

import org.objectweb.asm.Opcodes;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class TinyAnchor {

    // ===== tiny 解析 =====
    static final Map<String, String> clsObf2Deobf = new HashMap<String, String>();
    static final Map<String, String> clsDeobf2Obf = new HashMap<String, String>();
    /** deobf 类名 → obf 成员名 → 成员列表（消歧用）。 */
    static final Map<String, Map<String, List<TinyMember>>> fieldsByDeobfCls = new HashMap<String, Map<String, List<TinyMember>>>();
    static final Map<String, Map<String, List<TinyMember>>> methodsByDeobfCls = new HashMap<String, Map<String, List<TinyMember>>>();

    static class TinyMember {
        String obfName;
        String deobfName;
        String obfDesc;
    }

    static void parseTiny(String path) throws Exception {
        clsObf2Deobf.clear();
        clsDeobf2Obf.clear();
        fieldsByDeobfCls.clear();
        methodsByDeobfCls.clear();
        String curDeobfCls = null;
        java.io.BufferedReader r = new java.io.BufferedReader(
                new java.io.InputStreamReader(new FileInputStream(path), "UTF-8"));
        String line;
        while ((line = r.readLine()) != null) {
            if (line.startsWith("c\t")) {
                // [RC 带修复 2026-11-29] split 保留尾空列（-1）——retromcp RC tiny
                // 恒等类行形制=`c\t<真名>\t`（deobf 列空=类未混淆，Minecraft/
                // MinecraftApplet 等主类真名直存）；默认 split 丢尾空串致 p.length<3
                // 整行跳过、成员行错挂上一类块=锚面 Minecraft 宿主全 MISS。
                String[] p = line.split("\t", -1);
                if (p.length < 3) {
                    continue;
                }
                String deobf = p[2].isEmpty() ? p[1] : p[2];
                clsObf2Deobf.put(p[1], deobf);
                clsDeobf2Obf.put(deobf, p[1]);
                curDeobfCls = deobf;
                if (!fieldsByDeobfCls.containsKey(curDeobfCls)) {
                    fieldsByDeobfCls.put(curDeobfCls, new HashMap<String, List<TinyMember>>());
                    methodsByDeobfCls.put(curDeobfCls, new HashMap<String, List<TinyMember>>());
                }
            } else if (curDeobfCls != null && (line.startsWith("\tf\t") || line.startsWith("\tm\t"))) {
                String[] p = line.split("\t");
                // 前导 tab=空首元素：p[1]=f/m 标签 p[2]=obf-desc p[3]=obf名 p[4]=deobf名
                if (p.length < 5) {
                    continue;
                }
                TinyMember m = new TinyMember();
                m.obfDesc = p[2];
                m.obfName = p[3];
                m.deobfName = p[4];
                Map<String, List<TinyMember>> idx = line.charAt(1) == 'f'
                        ? fieldsByDeobfCls.get(curDeobfCls) : methodsByDeobfCls.get(curDeobfCls);
                List<TinyMember> l = idx.get(m.deobfName);
                if (l == null) {
                    l = new ArrayList<TinyMember>();
                    idx.put(m.deobfName, l);
                }
                l.add(m);
            }
        }
        r.close();
    }

    // ===== 槽→宿主语义表（genspec 基准侧反查消歧用） =====
    static final String W = "net/minecraft/src/World";
    static final String WI = "net/minecraft/src/WorldInfo";
    static final String EN = "net/minecraft/src/Entity";
    static final String EL = "net/minecraft/src/EntityLiving";
    static final String EP = "net/minecraft/src/EntityPlayer";
    static final String IP = "net/minecraft/src/InventoryPlayer";
    static final String MC = "net/minecraft/client/Minecraft";

    /** {slot, 宿主deobf类, kind(f|m|c), 基准obf desc 模式（* 通配、{槽名}=基准锚类槽字母内插）}。 */
    static final String[][] SLOT_TABLE = {
        {"setBlockM", W, "m", "(IIII)Z"},
        {"getBlockM", "net/minecraft/src/IBlockAccess", "m", "(III)I"},
        {"getMetaM", "net/minecraft/src/IBlockAccess", "m", "(III)I"},
        {"setMetaSilentM", W, "m", "(IIII)*"},
        {"getLightM", W, "m", "(III)I"},
        {"teGetM", "net/minecraft/src/IBlockAccess", "m", "(III)L*;"},
        {"getWorldInfoM", W, "m", "()L*;"},
        {"playSoundM", W, "m", "(DDDLjava/lang/String;FF)V"},
        {"spawnEntityM", W, "m", "(L{entityClassG};)Z"},
        {"setEntityDeadM", W, "m", "(L{entityClassG};)V"},
        {"entityListM", W, "m", "()Ljava/util/List;"},
        {"explodeM", W, "m", "(L*;DDDF)*"},
        {"saveWorldM", W, "m", "(L*;)V"},
        {"difficultyF", W, "f", "I"},
        {"rainStrF", W, "f", "F"},
        {"thunderStrF", W, "f", "F"},
        {"playerListF", W, "f", "Ljava/util/List;"},
        {"worldTimeF", WI, "f", "J"},
        {"randSeedF", WI, "f", "J"},
        {"spawnXF", WI, "f", "I"},
        {"spawnYF", WI, "f", "I"},
        {"spawnZF", WI, "f", "I"},
        {"gameTypeF", WI, "f", "I"},
        {"wiSetRainM", WI, "m", "(Z)V"},
        {"wiSetThunderM", WI, "m", "(Z)V"},
        {"posXF", EN, "f", "D"},
        {"posYF", EN, "f", "D"},
        {"posZF", EN, "f", "D"},
        {"motXF", EN, "f", "D"},
        {"motYF", EN, "f", "D"},
        {"motZF", EN, "f", "D"},
        {"yawF", EN, "f", "F"},
        {"pitchF", EN, "f", "F"},
        {"setPosRotM", EN, "m", "(DDDFF)V"},
        {"healthF", EL, "f", "I"},
        {"iframesF", EN, "f", "I"}, // heartsLife 宿主=Entity（0327 K/0629 aW/173 by/181 aa 惯例）
        {"sleepInBedM", EP, "m", "(III)L*;"},
        {"wakeUpM", EP, "m", "(ZZZ)V"},
        {"invF", EP, "f", "L*;"},
        {"effectsMapF", EL, "f", "Ljava/util/*;"},
        {"xpF", EP, "f", "I"},
        {"xpLevelF", EP, "f", "I"},
        {"playerLevelF", EP, "f", "I"},
        {"scoreF", EP, "f", "I"},
        {"xpCooldownF", EP, "f", "I"},
        {"addXpM", EP, "m", "(I)V"},
        {"increaseLevelM", EP, "m", "()V"},
        {"addEffectM", EL, "m", "(L{potionEffectClassG};)V"},
        {"removeEffectM", EL, "m", "(I)V"},
        {"clearEffectsM", EL, "m", "()V"},
        {"isActiveEffectM", EL, "m", "(L{potionClassG};)Z"},
        {"getActiveEffectM", EL, "m", "(L{potionClassG};)L{potionEffectClassG};"},
        {"foodStatsM", EP, "m", "()L{foodStatsClassG};"},
        {"biomeWcmM", "net/minecraft/src/IBlockAccess", "m", "()L*;"},
        {"biomeAtM", "net/minecraft/src/WorldChunkManager", "m", "(II)L*;"},
        {"biomeNameF", "net/minecraft/src/BiomeGenBase", "f", "Ljava/lang/String;"},
        {"foodLevelF", "net/minecraft/src/FoodStats", "f", "I"},
        {"foodSatF", "net/minecraft/src/FoodStats", "f", "I"},
        {"foodExhaustF", "net/minecraft/src/FoodStats", "f", "I"},
        {"foodTimerF", "net/minecraft/src/FoodStats", "f", "I"},
        {"invMainF", IP, "f", null},
        {"invArmorF", IP, "f", null},
        {"invCurF", IP, "f", "I"},
        {"addStackM", IP, "m", "(L*;)Z"},
        {"isCountF", "net/minecraft/src/ItemStack", "f", "I"},
        {"isIdF", "net/minecraft/src/ItemStack", "f", "I"},
        {"isDmgF", "net/minecraft/src/ItemStack", "f", "I"},
        {"itemsF", "net/minecraft/src/Item", "f", "[L{itemClassG};"},
        {"entityListLookupM", "net/minecraft/src/EntityList", "m", "(L*;)Ljava/lang/String;"},
        {"invSizeM", "net/minecraft/src/IInventory", "m", "()I"},
        {"invGetM", "net/minecraft/src/IInventory", "m", "(I)L*;"},
        {"invSetM", "net/minecraft/src/IInventory", "m", "(IL*;)V"},
        {"teBurnF", "net/minecraft/src/TileEntityFurnace", "f", "I"},
        {"teCookF", "net/minecraft/src/TileEntityFurnace", "f", "I"},
        {"hudPlayerF", MC, "f", null},
        {"hudFontF", MC, "f", null},
        {"hudSettingsF", MC, "f", null},
        {"hudDebugGateF", "net/minecraft/src/GameSettings", "f", "Z"}, // 消费=MCAHooks gf.getType().getDeclaredField（GameSettings.showDebugInfo，非 Minecraft 面——SlotVerify 弱检经不起 tiny 反查校准，173/181 表注对榫）
        {"sleepOkF", null, "f", "L{SLEEP_HOST};"}, // 宿主=sleepInBedM 返回类，动态定
        // 类槽
        {"entityClassG", EN, "c", null},
        {"entityListClassG", "net/minecraft/src/EntityList", "c", null},
        // [缺口取证批] Block 类槽+Region 六件面（b1.3+ McRegion 起，基准 ops 缺位=自动跳）
        {"blockClassG", "net/minecraft/src/Block", "c", null},
        {"regionFileClassG", "net/minecraft/src/RegionFile", "c", null},
        {"regionCacheClassG", "net/minecraft/src/RegionFileCache", "c", null},
        {"regionGetInM", "net/minecraft/src/RegionFile", "m", "(II)Ljava/io/DataInputStream;"},
        {"regionGetOutM", "net/minecraft/src/RegionFile", "m", "(II)Ljava/io/DataOutputStream;"},
        {"regionCachedM", "net/minecraft/src/RegionFile", "m", "(II)Z"},
        {"regionBoundsM", "net/minecraft/src/RegionFile", "m", "(II)Z"},
        {"regionOffsetM", "net/minecraft/src/RegionFile", "m", "(II)I"},
        {"itemClassG", "net/minecraft/src/Item", "c", null},
        {"itemEntityG", "net/minecraft/src/EntityItem", "c", null},
        {"foodStatsClassG", "net/minecraft/src/FoodStats", "c", null},
        {"potionClassG", "net/minecraft/src/Potion", "c", null},
        {"potionEffectClassG", "net/minecraft/src/PotionEffect", "c", null},
        {"xpOrbClassG", "net/minecraft/src/EntityXPOrb", "c", null},
    };

    static final String[][] MOB_TABLE = {
        {"pig", "net/minecraft/src/EntityPig"},
        {"sheep", "net/minecraft/src/EntitySheep"},
        {"creeper", "net/minecraft/src/EntityCreeper"},
        {"skeleton", "net/minecraft/src/EntitySkeleton"},
        {"zombie", "net/minecraft/src/EntityZombie"},
        {"spider", "net/minecraft/src/EntitySpider"},
        {"tnt", "net/minecraft/src/EntityTNTPrimed"},
        {"giant", "net/minecraft/src/EntityGiantZombie"},
        // [缺口取证批] mob 基底=EntityCreature（b1.2~b1.5 四基线同名，字母 fz/gm/gv/ht）
        {"mob", "net/minecraft/src/EntityCreature"},
    };

    static final String[] HOOK_KEYS = {"SAVE_WORLD", "LOAD_WORLD", "RUN_TICK", "HUD_RENDER"};

    /** [L-20] mob 简名断代表（retromcp 树 0327 起改名）。 */
    static final java.util.Map<String, String> MOB_SIMPLE_ALT = new java.util.HashMap<String, String>();
    static {
        MOB_SIMPLE_ALT.put("EntityTNTPrimed", "EntityTNT");
        MOB_SIMPLE_ALT.put("EntityGiantZombie", "EntityGiant");
    }

    /** [Infdev 带 L-19] genspec 宿主别名回退——主宿主不在 tiny 才启用
     *  （infdev retromcp=net/minecraft/game/* 命名系 vs beta/alpha src 系；
     *  IBA/WorldInfo infdev 无=声明/直读面宿主并 World）。 */
    static final String[][] HOST_ALIAS = {
        {W, "net/minecraft/game/world/World"},
        {"net/minecraft/src/IBlockAccess", "net/minecraft/game/world/World"},
        {WI, "net/minecraft/game/world/World"},
        {EN, "net/minecraft/game/entity/Entity"},
        {EL, "net/minecraft/game/entity/EntityLiving"},
        {EP, "net/minecraft/game/entity/player/EntityPlayer"},
        {IP, "net/minecraft/game/entity/player/InventoryPlayer"},
        {"net/minecraft/src/ItemStack", "net/minecraft/game/item/ItemStack"},
        {"net/minecraft/src/EntityList", "net/minecraft/game/entity/EntityList"},
        // [缺口取证批] b1.2 段无 WorldInfo 类（字段直挂 World）——仅主宿主不在 tiny 时启用
        {WI, W},
    };

    /** [缺口取证批] 全部别名按序（WorldInfo 双候=game/world/World(infdev)+src/World(b1.2 段)） */
    static java.util.List<String> hostAliases(String host) {
        java.util.List<String> out = new java.util.ArrayList<String>();
        for (String[] r : HOST_ALIAS) {
            if (r[0].equals(host) && !out.contains(r[1])) {
                out.add(r[1]);
            }
        }
        return out;
    }

    /** [Infdev 带 L-19] anchor 宿主简名回退——infdev 带双命名系（0227-0625=
     *  retromcp game/* vs 0627+=src/*，简名一致）；spec 宿主在目标 tiny 精确缺位
     *  时按简名匹配重试（World/Entity/ItemStack… 简名在 tiny 类表内唯一）。 */
    static String resolveCls(String deobfCls) {
        if (deobfCls == null || clsDeobf2Obf.containsKey(deobfCls)) {
            return deobfCls;
        }
        String simple = deobfCls.substring(deobfCls.lastIndexOf('/') + 1);
        for (String k : clsDeobf2Obf.keySet()) {
            if (k.substring(k.lastIndexOf('/') + 1).equals(simple)) {
                return k;
            }
        }
        return null;
    }

    // ===== desc 转换 =====
    /** obf desc → deobf desc（L<obf>; → L<deobf>;；tiny 缺类=保留原样并记 miss）。 */
    static String obfDescToDeobf(String desc, List<String> missing) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < desc.length()) {
            char c = desc.charAt(i);
            if (c == 'L') {
                int e = desc.indexOf(';', i);
                String t = desc.substring(i + 1, e);
                String d = clsObf2Deobf.get(t);
                if (d == null) {
                    d = t;
                    if (missing != null) {
                        missing.add(t);
                    }
                }
                sb.append('L').append(d).append(';');
                i = e + 1;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    /** deobf desc → obf desc（目标 tiny 缺类=null=该槽 MISS）。 */
    static String deobfDescToObf(String desc) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < desc.length()) {
            char c = desc.charAt(i);
            if (c == 'L') {
                int e = desc.indexOf(';', i);
                String t = desc.substring(i + 1, e);
                if (t.startsWith("java/")) {
                    sb.append('L').append(t).append(';');
                } else {
                    String r = resolveCls(t); // [Infdev 带] 双命名系=简名回退
                    String o = r == null ? null : clsDeobf2Obf.get(r);
                    if (o == null) {
                        return null;
                    }
                    sb.append('L').append(o).append(';');
                }
                i = e + 1;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    /** 模式匹配：* 匹配任意串（非贪婪简化=逐段）。 */
    static boolean matchPat(String pat, String s) {
        if (pat.indexOf('*') < 0) {
            return pat.equals(s);
        }
        String[] seg = pat.split("\\*", -1);
        int pos = 0;
        for (int k = 0; k < seg.length; k++) {
            if (seg[k].isEmpty()) {
                continue;
            }
            int at = s.indexOf(seg[k], pos);
            if (at < 0) {
                return false;
            }
            if (k == 0 && at != 0) {
                return false;
            }
            pos = at + seg[k].length();
        }
        if (!seg[seg.length - 1].isEmpty() && !s.endsWith(seg[seg.length - 1])) {
            return false;
        }
        return true;
    }

    static List<TinyMember> lookupCands(Map<String, List<TinyMember>> idx, String[] names) {
        if (idx == null) {
            return null;
        }
        for (String nm : names) {
            if (nm == null) {
                continue;
            }
            List<TinyMember> l = idx.get(nm);
            if (l != null && !l.isEmpty()) {
                return l;
            }
        }
        return null;
    }

    // ===== genspec =====
    @SuppressWarnings("unchecked")
    static void genspec(String anchorPath, String tinyPath, String outPath) throws Exception {
        parseTiny(tinyPath);
        Map<String, Object> base = SlotVerify.J.parse(new String(SlotVerify.readAll(new FileInputStream(anchorPath)), "UTF-8"));
        Map<String, Object> ops = (Map<String, Object>) base.get("ops");
        Map<String, Object> hooks = (Map<String, Object>) base.get("hooks");
        if (ops == null || hooks == null) {
            // [缺口取证批] 旧 mca-anchor targets 形（a1.2.6 等保留锚）无 ops/hooks 段，不可作 genspec 基准
            System.out.println("genspec: 基准件无 ops/hooks 段（旧 targets 形），拒绝");
            return;
        }

        Map<String, Object> spec = new LinkedHashMap<String, Object>();
        spec.put("baseVersion", base.get("versionId"));
        Map<String, Object> slots = new LinkedHashMap<String, Object>();
        List<String> unresolved = new ArrayList<String>();

        // sleepOkF 动态宿主：sleepInBedM 返回类 deobf
        String sleepHost = null;
        String sbm = (String) ops.get("sleepInBedM");
        if (sbm != null) {
            for (Map.Entry<String, List<TinyMember>> e : methodsByDeobfCls.get(EP).entrySet()) {
                for (TinyMember m : e.getValue()) {
                    if (m.obfName.equals(sbm) && matchPat("(III)L*;", m.obfDesc)) {
                        sleepHost = clsObf2Deobf.get(m.obfDesc.substring("(III)L".length(), m.obfDesc.length() - 1));
                    }
                }
            }
        }
        // obf 反查索引（genspec 专用）：类 → obf 名 → 成员列表
        Map<String, Map<String, List<TinyMember>>> obfIdxF = invert(fieldsByDeobfCls);
        Map<String, Map<String, List<TinyMember>>> obfIdxM = invert(methodsByDeobfCls);

        for (String[] row : SLOT_TABLE) {
            String slot = row[0];
            String host = row[1];
            String kind = row[2];
            String pat = row[3];
            Object v = ops.get(slot);
            if (v == null) {
                continue; // 基准即 null=不产规格
            }
            if (pat != null) {
                pat = expandPat(pat, ops, sleepHost);
            }
            if (slot.equals("saveWorldM") && ops.get("saveWorldDesc") != null) {
                pat = (String) ops.get("saveWorldDesc"); // 包装壳全形消歧（a 重载八形面）
            }
            if ("c".equals(kind)) {
                String deobf = clsObf2Deobf.get(((String) v).replace('.', '/'));
                if (deobf == null) {
                    unresolved.add(slot + "=" + v + " 类不在 tiny");
                    continue;
                }
                Map<String, Object> e = new LinkedHashMap<String, Object>();
                e.put("k", "c");
                e.put("c", deobf);
                slots.put(slot, e);
                continue;
            }
            if (slot.equals("sleepOkF")) {
                if (sleepHost == null) {
                    unresolved.add("sleepOkF 宿主派生失败");
                    continue;
                }
                host = sleepHost;
            }
            String letter = (String) v;
            Map<String, List<TinyMember>> idx = "f".equals(kind) ? obfIdxF.get(host) : obfIdxM.get(host);
            if (idx == null) {
                for (String alias : hostAliases(host)) {
                    idx = "f".equals(kind) ? obfIdxF.get(alias) : obfIdxM.get(alias);
                    if (idx != null) {
                        host = alias;
                        break;
                    }
                }
            }
            if (idx == null) {
                unresolved.add(slot + " 宿主 " + host + " 不在 tiny");
                continue;
            }
            List<TinyMember> cands = idx == null ? null : idx.get(letter);
            TinyMember pick = null;
            int n = 0;
            if (cands != null) {
                for (TinyMember m : cands) {
                    if (pat == null || matchPat(pat, m.obfDesc)) {
                        pick = m;
                        n++;
                    }
                }
            }
            if (n == 0) {
                // 字段名=字母但 desc 模式不合（如 effectsMapF=HashMap 形）：放宽=取唯一同名
                if (cands != null && cands.size() == 1) {
                    pick = cands.get(0);
                    n = 1;
                }
            }
            if (n != 1) {
                unresolved.add(slot + "=" + letter + " @" + host + " 反查候选=" + n + " pat=" + pat);
                continue;
            }
            List<String> miss = new ArrayList<String>();
            Map<String, Object> e = new LinkedHashMap<String, Object>();
            e.put("k", kind);
            e.put("c", host);
            e.put("n", pick.deobfName);
            e.put("dd", obfDescToDeobf(pick.obfDesc, miss));
            if (!miss.isEmpty()) {
                e.put("dd-missing-types", String.join(",", miss));
            }
            slots.put(slot, e);
        }
        spec.put("slots", slots);

        Map<String, Object> mobs = new LinkedHashMap<String, Object>();
        for (String[] row : MOB_TABLE) {
            String name = row[1];
            if (!clsDeobf2Obf.containsKey(name)) {
                // [Infdev 带] game/entity/{animal,monster,misc} 系=简名回退；仍缺=null
                String simple = name.substring(name.lastIndexOf('/') + 1);
                String found = null;
                for (String k : clsDeobf2Obf.keySet()) {
                    if (k.substring(k.lastIndexOf('/') + 1).equals(simple)) {
                        found = k;
                        break;
                    }
                }
                name = found;
            }
            mobs.put(row[0], name);
        }
        spec.put("mobs", mobs);

        Map<String, Object> hs = new LinkedHashMap<String, Object>();
        for (String k : HOOK_KEYS) {
            Object hv = hooks.get(k);
            Map<String, Object> h;
            if (hv instanceof String) {
                // [缺口取证批] mca-runtime-v1 平铺形 class|method|desc|access|expectedHits|injectMode
                String[] seg = ((String) hv).split("\\|");
                if (seg.length < 6) {
                    unresolved.add("hook." + k + " pipe 形不完整 " + hv);
                    continue;
                }
                h = new LinkedHashMap<String, Object>();
                h.put("class", seg[0]);
                h.put("method", seg[1]);
                h.put("desc", seg[2]);
                h.put("access", seg[3]);
                h.put("expectedHits", seg[4]);
                h.put("injectMode", seg[5]);
            } else {
                h = (Map<String, Object>) hv;
            }
            if (h == null) {
                // [Infdev 早期段 L-20] 基准锚可缺某钩（0327 组无 LOAD_WORLD=
                // 基线走 LOAD_CHUNK/ctor 设计）——跳过记账，spec 缺段由批跑侧补
                unresolved.add("hook." + k + " 基准锚无此钩");
                continue;
            }
            String hc = (String) h.get("class");
            String hm = (String) h.get("method");
            String hd = (String) h.get("desc");
            String deobfCls = clsObf2Deobf.get(hc);
            if (deobfCls == null) {
                unresolved.add("hook." + k + " 类 " + hc + " 不在 tiny");
                continue;
            }
            List<TinyMember> cands = obfIdxM.get(deobfCls) == null ? null : obfIdxM.get(deobfCls).get(hm);
            TinyMember pick = null;
            int n = 0;
            if (cands != null) {
                for (TinyMember m : cands) {
                    if (m.obfDesc.equals(hd)) {
                        pick = m;
                        n++;
                    }
                }
            }
            if (n != 1) {
                unresolved.add("hook." + k + " " + hm + hd + " 反查候选=" + n);
                continue;
            }
            Map<String, Object> e = new LinkedHashMap<String, Object>();
            e.put("c", deobfCls);
            e.put("n", pick.deobfName);
            e.put("dd", obfDescToDeobf(hd, null));
            e.put("bn", hm); // 基准混淆形=钩降级后备（tiny 无名版如 pre3 runTick）
            e.put("bd", hd);
            e.put("injectMode", h.get("injectMode"));
            e.put("expectedHits", h.get("expectedHits"));
            hs.put(k, e);
        }
        spec.put("hooks", hs);

        // 保留旧 spec 中人工注入的别名面（n2/n3 重生成不丢账）
        java.io.File old = new java.io.File(outPath);
        if (old.exists()) {
            Map<String, Object> prev = SlotVerify.J.parse(new String(SlotVerify.readAll(new FileInputStream(old)), "UTF-8"));
            Map<String, Object> ps = (Map<String, Object>) prev.get("slots");
            if (ps != null) {
                for (Map.Entry<String, Object> pe : ps.entrySet()) {
                    Map<String, Object> tse = (Map<String, Object>) slots.get(pe.getKey());
                    Map<String, Object> pse = (Map<String, Object>) pe.getValue();
                    if (tse != null && pse != null) {
                        if (pse.get("n2") != null) {
                            tse.put("n2", pse.get("n2"));
                        }
                        if (pse.get("n3") != null) {
                            tse.put("n3", pse.get("n3"));
                        }
                    }
                }
            }
        }

        String js = SlotVerify.jsonOf(spec);
        FileOutputStream fo = new FileOutputStream(outPath);
        fo.write(js.getBytes("UTF-8"));
        fo.close();
        System.out.println("genspec: slots=" + slots.size() + " hooks=" + hs.size()
                + (unresolved.isEmpty() ? " ALL-RESOLVED" : " UNRESOLVED(" + unresolved.size() + ")"));
        for (String u : unresolved) {
            System.out.println("  UNRES " + u);
        }
    }

    static String expandPat(String pat, Map<String, Object> ops, String sleepHost) {
        // {slotName}=基准锚类槽字母内插；{SLEEP_HOST}=sleepInBedM 返回类字母
        while (pat.indexOf('{') >= 0) {
            int a = pat.indexOf('{');
            int b = pat.indexOf('}', a);
            String key = pat.substring(a + 1, b);
            String val = key.equals("SLEEP_HOST") ? sleepHost : (String) ops.get(key);
            if (val == null) {
                return pat.substring(0, a) + "§NULL§" + pat.substring(b + 1);
            }
            pat = pat.substring(0, a) + val + pat.substring(b + 1);
        }
        return pat;
    }

    // ===== anchor =====
    @SuppressWarnings("unchecked")
    static void anchor(String specPath, String tinyPath, String jarPath, String versionId, String outPath) throws Exception {
        parseTiny(tinyPath);
        Map<String, Object> spec = SlotVerify.J.parse(new String(SlotVerify.readAll(new FileInputStream(specPath)), "UTF-8"));
        SlotVerify.CLS.clear();
        SlotVerify.CACHE.clear();
        ZipFile zf = new ZipFile(jarPath);
        java.util.Enumeration<? extends ZipEntry> en = zf.entries();
        while (en.hasMoreElements()) {
            ZipEntry e = en.nextElement();
            if (e.getName().endsWith(".class")) {
                SlotVerify.CLS.put(e.getName().substring(0, e.getName().length() - 6), SlotVerify.readAll(zf.getInputStream(e)));
            }
        }
        zf.close();
        String sha1 = SlotVerify.sha1Hex(jarPath);

        Map<String, Object> slots = (Map<String, Object>) spec.get("slots");
        Map<String, Object> ops = new LinkedHashMap<String, Object>();
        Map<String, String> resolvedDesc = new HashMap<String, String>();
        List<String> report = new ArrayList<String>();
        int pass = 0;

        // 类槽先行
        for (Map.Entry<String, Object> e : slots.entrySet()) {
            Map<String, Object> se = (Map<String, Object>) e.getValue();
            if (!"c".equals(se.get("k"))) {
                continue;
            }
            String deobfCls = resolveCls((String) se.get("c"));
            String obf = deobfCls == null ? null : clsDeobf2Obf.get(deobfCls);
            if (obf != null && SlotVerify.CLS.containsKey(obf)) {
                ops.put(e.getKey(), obf);
                pass++;
            } else {
                ops.put(e.getKey(), null);
                report.add("MISS " + e.getKey() + " 类 " + se.get("c") + " obf=" + obf);
            }
        }

        for (Map.Entry<String, Object> e : slots.entrySet()) {
            String slot = e.getKey();
            Map<String, Object> se = (Map<String, Object>) e.getValue();
            String kind = (String) se.get("k");
            if ("c".equals(kind)) {
                continue;
            }
            String deobfCls = resolveCls((String) se.get("c"));
            String name = (String) se.get("n");
            String dd = (String) se.get("dd");
            if (deobfCls == null) {
                ops.put(slot, null);
                report.add("MISS " + slot + " 宿主 " + se.get("c") + " 不在目标 tiny");
                continue;
            }
            String obfCls = clsDeobf2Obf.get(deobfCls);
            // 别名面：n2/n3=逐版命名漂移替补名（人工诊断注入，如 pre2 xp→pre5 totalXP）
            String[] names = { name, (String) se.get("n2"), (String) se.get("n3") };
            Map<String, List<TinyMember>> idx = "f".equals(kind) ? fieldsByDeobfCls.get(deobfCls) : methodsByDeobfCls.get(deobfCls);
            List<TinyMember> cands = lookupCands(idx, names);
            if (cands == null || cands.isEmpty()) {
                // 宿主回退：接口/实现类声明位逐版漂移（IBlockAccess↔World 面，
                // [Infdev 带] IBA 双命名系=src/game 两形都试）
                String[] alts = { "net/minecraft/src/IBlockAccess",
                        "net/minecraft/game/world/IBlockAccess", W };
                for (int ai = 0; ai < alts.length && (cands == null || cands.isEmpty()); ai++) {
                    String alt = alts[ai];
                    if (alt.equals(deobfCls)) {
                        continue;
                    }
                    Map<String, List<TinyMember>> idx2 = "f".equals(kind) ? fieldsByDeobfCls.get(alt) : methodsByDeobfCls.get(alt);
                    List<TinyMember> c2 = lookupCands(idx2, names);
                    if (c2 != null && !c2.isEmpty() && clsDeobf2Obf.get(alt) != null) {
                        deobfCls = alt;
                        obfCls = clsDeobf2Obf.get(alt);
                        cands = c2;
                        report.add("HOST-FALLBACK " + slot + " → " + alt);
                    }
                }
            }
            if (cands == null || cands.isEmpty()) {
                ops.put(slot, null);
                report.add("MISS " + slot + " " + deobfCls + "." + name + " 不在目标 tiny");
                continue;
            }
            TinyMember pick = null;
            int n = 0;
            String wantDesc = dd == null ? null : deobfDescToObf(dd);
            if (wantDesc == null && dd != null) {
                ops.put(slot, null);
                report.add("MISS " + slot + " desc 类型缺失 " + dd);
                continue;
            }
            for (TinyMember m : cands) {
                if (wantDesc == null || m.obfDesc.equals(wantDesc)) {
                    pick = m;
                    n++;
                }
            }
            if (n == 0) {
                // desc 不合但名唯一=漂移候选（如 setMetaSilentM Z→V）
                if (cands.size() == 1) {
                    pick = cands.get(0);
                    report.add("DRIFT " + slot + " " + deobfCls + "." + name + " 基准dd=" + dd + " 目标实形=" + pick.obfName + pick.obfDesc + "（已采纳）");
                    n = 1;
                } else {
                    ops.put(slot, null);
                    StringBuilder b = new StringBuilder();
                    for (TinyMember m : cands) {
                        b.append(m.obfName).append(m.obfDesc).append("/");
                    }
                    report.add("AMBIG " + slot + " " + deobfCls + "." + name + " dd不合 候选=" + b);
                    continue;
                }
            } else if (n > 1) {
                ops.put(slot, null);
                report.add("AMBIG " + slot + " " + deobfCls + "." + name + " 同 dd 多 obf 形");
                continue;
            }
            boolean jarOk = "f".equals(kind)
                    ? SlotVerify.hasField(obfCls, pick.obfName, pick.obfDesc)
                    : SlotVerify.hasMethod(obfCls, pick.obfName, pick.obfDesc);
            if (!jarOk) {
                ops.put(slot, null);
                report.add("JAR-MISMATCH " + slot + " tiny=" + pick.obfName + pick.obfDesc + " @" + obfCls);
                continue;
            }
            ops.put(slot, pick.obfName);
            resolvedDesc.put(slot, pick.obfDesc);
            pass++;
        }

        // desc 伴生槽=直接取该槽解析实形（同名重载面严禁模式扫描——回灌校准批教训）
        ops.put("saveWorldDesc", resolvedDesc.get("saveWorldM"));
        ops.put("setPosRotDesc", resolvedDesc.get("setPosRotM"));
        ops.put("capSleep", ops.get("sleepInBedM") != null ? Boolean.TRUE : Boolean.FALSE);
        ops.put("addEffectDesc", resolvedDesc.get("addEffectM"));
        // [缺口取证批] region 读写面 Desc 伴生键（DataInput/OutputStream 非混淆，直取实形）
        ops.put("regionGetInDesc", resolvedDesc.get("regionGetInM"));
        ops.put("regionGetOutDesc", resolvedDesc.get("regionGetOutM"));
        String pec = (String) ops.get("potionEffectClassG");
        ops.put("potionEffectCtorDesc", pec != null && SlotVerify.CLS.containsKey(pec) ? "(III)V" : null);

        String[] keepNull = {"playerF", "entityTypeM", "light6M", "observersF", "scatterClassG", "idCrops", "idSapling", "cropsRipeMeta"};
        for (String k : keepNull) {
            if (!ops.containsKey(k)) {
                ops.put(k, null);
            }
        }

        Map<String, Object> mobs = new LinkedHashMap<String, Object>();
        Map<String, Object> mobSpec = (Map<String, Object>) spec.get("mobs");
        for (Map.Entry<String, Object> e : mobSpec.entrySet()) {
            if (e.getValue() == null) {
                // [缺口取证批] spec 侧基线即无名（如 giant 未入世）=直通 null 记账，不再 lastIndexOf 炸
                mobs.put(e.getKey(), null);
                report.add("MISS mob." + e.getKey() + " spec 无名");
                continue;
            }
            String deobfCls = resolveCls((String) e.getValue());
            if (deobfCls == null) {
                // [L-20] mob 类名断代别名（0327 起 EntityTNTPrimed→EntityTNT、
                // EntityGiantZombie→EntityGiant，retromcp 树改名）
                String simple = ((String) e.getValue()).substring(((String) e.getValue()).lastIndexOf('/') + 1);
                String alt = MOB_SIMPLE_ALT.get(simple);
                if (alt != null) {
                    for (String k : clsDeobf2Obf.keySet()) {
                        if (k.substring(k.lastIndexOf('/') + 1).equals(alt)) {
                            deobfCls = k;
                            report.add("MOB-ALT " + e.getKey() + " " + simple + "→" + alt);
                            break;
                        }
                    }
                }
            }
            String obf = deobfCls == null ? null : clsDeobf2Obf.get(deobfCls);
            if (obf != null && SlotVerify.CLS.containsKey(obf)) {
                mobs.put(e.getKey(), obf);
                pass++;
            } else {
                mobs.put(e.getKey(), null);
                report.add("MISS mob." + e.getKey() + " " + deobfCls);
            }
        }
        if (!mobs.containsKey("mob")) {
            mobs.put("mob", null);
        }
        ops.put("mobClasses", mobs);

        Map<String, Object> hooks = new LinkedHashMap<String, Object>();
        Map<String, Object> hookSpec = (Map<String, Object>) spec.get("hooks");
        for (Map.Entry<String, Object> e : hookSpec.entrySet()) {
            String k = e.getKey();
            Map<String, Object> he = (Map<String, Object>) e.getValue();
            String deobfCls = resolveCls((String) he.get("c"));
            String name = (String) he.get("n");
            String dd = (String) he.get("dd");
            if (deobfCls == null) {
                report.add("MISS hook." + k + " 类 " + he.get("c") + " 不在目标 tiny");
                continue;
            }
            String obfCls = clsDeobf2Obf.get(deobfCls);
            // [Infdev 早期段 L-20] 钩名逐版漂移（0618 tick vs 早期 runTick、
            // changeWorld vs changeWorld2）——n2/n3 别名面与槽段同构
            List<TinyMember> cands = lookupCands(
                    methodsByDeobfCls.get(deobfCls),
                    new String[] { name, (String) he.get("n2"), (String) he.get("n3") });
            String wantDesc = deobfDescToObf(dd);
            TinyMember pick = null;
            int n = 0;
            if (cands != null) {
                for (TinyMember m : cands) {
                    if (wantDesc != null && m.obfDesc.equals(wantDesc)) {
                        pick = m;
                        n++;
                    }
                }
            }
            if (n != 1 && cands != null && cands.size() == 1) {
                // [L-20] 钩 desc 漂移放宽：名唯一命中但形不合=采纳（0327
                // changeWorld2 单参形），实 jar 核验照常
                pick = cands.get(0);
                n = 1;
                report.add("HOOK-DRIFT " + k + " 基准dd=" + dd + " 目标实形="
                        + pick.obfName + pick.obfDesc + "（已采纳）");
            }
            String hm;
            String hd;
            boolean fromFallback = false;
            if (n == 1) {
                hm = pick.obfName;
                hd = pick.obfDesc;
            } else {
                // 钩降级后备：tiny 无名版（pre3 runTick 型）借基准混淆形实 jar 直验
                hm = (String) he.get("bn");
                hd = (String) he.get("bd");
                if (hm == null || hd == null) {
                    report.add("AMBIG/MISS hook." + k + " " + deobfCls + "." + name + " dd=" + dd + " 候选=" + (cands == null ? 0 : cands.size()));
                    continue;
                }
                fromFallback = true;
            }
            SlotVerify.Info ii = SlotVerify.load(obfCls);
            int acc = -1;
            if (ii != null) {
                for (SlotVerify.M m : ii.methods) {
                    if (m.name.equals(hm) && m.desc.equals(hd)) {
                        acc = m.access & 0xFFFF;
                    }
                }
            }
            if (acc < 0) {
                report.add("JAR-MISMATCH hook." + k + " " + hm + hd + " @" + obfCls);
                continue;
            }
            if (fromFallback && (acc & Opcodes.ACC_PUBLIC) == 0) {
                report.add("MISS hook." + k + " 降级形 " + obfCls + "." + hm + hd + " 非 public=注入不可达");
                continue;
            }
            if (fromFallback) {
                report.add("HOOK-FALLBACK " + k + "=" + obfCls + "." + hm + hd + "（目标 tiny 无名，借基准混淆形实 jar 直验）");
            }
            Map<String, Object> h = new LinkedHashMap<String, Object>();
            h.put("class", obfCls);
            h.put("method", hm);
            h.put("desc", hd);
            h.put("access", "0x" + String.format("%04X", acc));
            h.put("expectedHits", he.get("expectedHits"));
            h.put("injectMode", he.get("injectMode"));
            h.put("note", fromFallback
                    ? "TinyAnchor=基准混淆形降级直验（目标 tiny 无名；实 jar 同形核验通过）；活体待验"
                    : "TinyAnchor=tiny 直建（deobf " + deobfCls + "." + name + "）；注入语义随基准带，活体待验");
            hooks.put(k, h);
            pass++;
            report.add("HOOK " + k + "=" + obfCls + "." + hm + hd + " access=0x" + String.format("%04X", acc));
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{\n  \"schema\": \"mca-fingerprint-v1\",\n");
        sb.append("  \"versionId\": \"").append(versionId).append("\",\n");
        sb.append("  \"family\": \"G3\",\n");
        sb.append("  \"jar\": \"%APPDATA%/.minecraft/versions/").append(versionId).append("/").append(versionId).append(".jar\",\n");
        sb.append("  \"jarSha1\": \"").append(sha1).append("\",\n");
        sb.append("  \"provenance\": {\n    \"evidence\": \"TinyAnchor 直建（tiny+实 jar ASM 核验），PASS=").append(pass).append("，报告=note\",\n");
        sb.append("    \"mode\": \"tiny-anchor\",\n");
        sb.append("    \"note\": \"")
          .append(String.join(" | ", report).replace("\\", "/").replace("\"", "'"))
          .append("\"\n  },\n");
        sb.append("  \"hooks\": ").append(SlotVerify.jsonOf(hooks)).append(",\n");
        sb.append("  \"ops\": ").append(SlotVerify.jsonOf(ops)).append(",\n");
        sb.append("  \"capabilities\": ").append(SlotVerify.jsonOf(capSkeleton(ops))).append("\n}\n");
        FileOutputStream fo = new FileOutputStream(outPath);
        fo.write(sb.toString().getBytes("UTF-8"));
        fo.close();

        System.out.println("anchor: " + versionId + " sha1=" + sha1.substring(0, 12) + " PASS=" + pass);
        for (String r : report) {
            System.out.println("  " + r);
        }
        System.out.println("draft: " + outPath);
    }

    static Map<String, Map<String, List<TinyMember>>> invert(Map<String, Map<String, List<TinyMember>>> src) {
        Map<String, Map<String, List<TinyMember>>> out = new HashMap<String, Map<String, List<TinyMember>>>();
        for (Map.Entry<String, Map<String, List<TinyMember>>> e : src.entrySet()) {
            Map<String, List<TinyMember>> obf = new HashMap<String, List<TinyMember>>();
            for (List<TinyMember> l : e.getValue().values()) {
                for (TinyMember m : l) {
                    List<TinyMember> t = obf.get(m.obfName);
                    if (t == null) {
                        t = new ArrayList<TinyMember>();
                        obf.put(m.obfName, t);
                    }
                    t.add(m);
                }
            }
            out.put(e.getKey(), obf);
        }
        return out;
    }

    /** 目标 tiny 内按 obf 名+形制模式取混淆 desc（desc 伴生槽用）。 */
    static String obfOf(String deobfCls, String obfName, String pat) {
        Map<String, List<TinyMember>> m = methodsByDeobfCls.get(deobfCls);
        if (m == null) {
            return null;
        }
        for (List<TinyMember> l : m.values()) {
            for (TinyMember t : l) {
                if (t.obfName.equals(obfName) && (pat == null || matchPat(pat, t.obfDesc))) {
                    return t.obfDesc;
                }
            }
        }
        return null;
    }

    /** capabilities 骨架：全 OK 起步，MISS 槽对应能力人工改判（草稿=待审非终账）。 */
    static Map<String, Object> capSkeleton(Map<String, Object> ops) {
        Map<String, Object> c = new LinkedHashMap<String, Object>();
        String[] all = {"place", "dig", "getblock", "getblocks", "fill", "replace", "getmeta", "setmeta",
            "getlight", "getinfo", "settime", "setspawn", "save", "tp", "setlook", "setmotion", "getplayer",
            "sethealth", "give", "inv", "setarmor", "clearinv", "spawn", "drop", "explode", "clear",
            "entitylist", "playsound", "grow", "genscatter", "getchest", "setchest", "getfurnace",
            "setfurnace", "getbiome", "invulnerable", "kill", "clone", "setdifficulty", "weather",
            "sleep", "setxp", "giveeffect", "removeeffect", "sethunger", "setgamemode", "getxp",
            "gethunger", "listops"};
        for (String k : all) {
            c.put(k, "PENDING-REVIEW");
        }
        // 结构断代随基准带判决（非本工具判据）：
        c.put("setmeta", "UNSUPPORTED");
        c.put("grow", "UNSUPPORTED");
        c.put("genscatter", "UNSUPPORTED");
        return c;
    }

    // ===== dump：硬编码表+GROUPS 钩组→锚 JSON 形（老 B5 代锚 a1.2.0/a1.1.2_01 的
    // JSON ops 段空缺，genspec 输入改走内建表反射转写，零手抄） =====
    @SuppressWarnings("unchecked")
    static void dump(String versionId, String outPath) throws Exception {
        com.mcworldagent.agent.VersionTable t =
                com.mcworldagent.agent.VersionRegistry.byVersionId(versionId);
        if (t == null) throw new RuntimeException("dump: no table for " + versionId);
        java.lang.reflect.Field[] fs =
                com.mcworldagent.agent.VersionTable.class.getDeclaredFields();
        java.util.Arrays.sort(fs, new java.util.Comparator<java.lang.reflect.Field>() {
            public int compare(java.lang.reflect.Field x, java.lang.reflect.Field y) {
                return x.getName().compareTo(y.getName());
            }
        });
        StringBuilder sb = new StringBuilder();
        sb.append("{\"versionId\":\"").append(versionId)
          .append("\",\"jarSha1\":\"").append(t.jarSha1).append("\",\"ops\":{");
        boolean first = true;
        for (java.lang.reflect.Field f : fs) {
            if (!java.lang.reflect.Modifier.isPublic(f.getModifiers())) continue;
            String n = f.getName();
            if (n.equals("versionId") || n.equals("jarSha1") || n.equals("family")
                    || n.equals("mobClasses") || n.equals("hookSpecs")) continue;
            Object v = f.get(t);
            if (!first) sb.append(',');
            first = false;
            sb.append('"').append(n).append("\":");
            if (v == null) sb.append("null");
            else sb.append('"').append(v.toString()).append('"');
        }
        sb.append("},\"mobClasses\":{");
        first = true;
        java.lang.reflect.Field mf =
                com.mcworldagent.agent.VersionTable.class.getDeclaredField("mobClasses");
        mf.setAccessible(true);
        java.util.Map<String, Object> mc = (java.util.Map<String, Object>) mf.get(t);
        for (java.util.Map.Entry<String, Object> me : mc.entrySet()) {
            if (!first) sb.append(',');
            first = false;
            sb.append('"').append(me.getKey()).append("\":");
            if (me.getValue() == null) sb.append("null");
            else sb.append('"').append(me.getValue().toString()).append('"');
        }
        sb.append("},\"hooks\":{");
        java.lang.reflect.Field gf =
                com.mcworldagent.agent.HookTargets.class.getDeclaredField("GROUPS");
        gf.setAccessible(true);
        java.util.Map<String, com.mcworldagent.agent.HookTargets.Target[]> groups =
                (java.util.Map<String, com.mcworldagent.agent.HookTargets.Target[]>) gf.get(null);
        com.mcworldagent.agent.HookTargets.Target[] arr = groups.get(versionId);
        if (arr == null) throw new RuntimeException("dump: no GROUPS for " + versionId);
        first = true;
        for (com.mcworldagent.agent.HookTargets.Target tg : arr) {
            String hid = hookKeyOf(tg.hookId);
            boolean known = false;
            for (String k : HOOK_KEYS) if (k.equals(hid)) known = true;
            if (!known) continue;
            if (!first) sb.append(',');
            first = false;
            sb.append('"').append(hid).append("\":{\"class\":\"").append(tg.className)
              .append("\",\"method\":\"").append(tg.methodName)
              .append("\",\"desc\":\"").append(tg.desc)
              .append("\",\"access\":\"0x").append(Integer.toHexString(tg.access))
              .append("\",\"expectedHits\":").append(tg.expectedHits)
              .append(",\"injectMode\":\"").append(modeName(tg.injectMode))
              .append("\",\"note\":\"dump\"}");
        }
        sb.append("}}");
        java.io.OutputStream os = new java.io.FileOutputStream(outPath);
        os.write(sb.toString().getBytes("UTF-8"));
        os.close();
        System.out.println("dump: " + versionId + " -> " + outPath);
    }

    static String modeName(int m) {
        if (m == 1) return "ENTRY";
        if (m == 2) return "ENTRY_AND_RESULT";
        if (m == 4) return "EXIT";
        return "MODE" + m;
    }

    /** hookId 值形（"save-world"）→ JSON 键形（"SAVE_WORLD"）——hookIdOf 逆映。 */
    static String hookKeyOf(String id) {
        return id == null ? null : id.toUpperCase().replace('-', '_');
    }

    public static void main(String[] a) throws Exception {
        if (a.length >= 4 && a[0].equals("genspec")) {
            genspec(a[1], a[2], a[3]);
            return;
        }
        if (a.length >= 6 && a[0].equals("anchor")) {
            anchor(a[1], a[2], a[3], a[4], a[5]);
            return;
        }
        if (a.length >= 3 && a[0].equals("dump")) {
            dump(a[1], a[2]);
            return;
        }
        System.out.println("usage: TinyAnchor genspec <baseAnchor> <baseTiny> <outSpec>");
        System.out.println("   or: TinyAnchor anchor <spec> <targetTiny> <targetJar> <versionId> <outDraft>");
        System.out.println("   or: TinyAnchor dump <versionId> <outAnchorJSON>");
        System.exit(2);
    }
}
