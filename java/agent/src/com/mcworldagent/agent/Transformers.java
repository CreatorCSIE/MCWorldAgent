package com.mcworldagent.agent;

import com.mcworldagent.agent.modules.earlyindev.IsoAsm;
import com.mcworldagent.agent.modules.earlyindev.IsoFix;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.lang.instrument.ClassFileTransformer;
import java.security.ProtectionDomain;

/**
 * 严格匹配织入器：先验 HookTargets 指纹（类名→方法名→描述符→access→命中数），
 * 全中才 ASM 注入；任一不符 → UNSUPPORTED 日志 + 整类跳过（绝不静默错钩）。
 *
 * 注入序列均为对称压弹（压入局部变量/复制返回值 → INVOKESTATIC 弹回原形），
 * 不新增控制流，故不重算 StackMapTable（ClassWriter 仅 COMPUTE_MAXS，
 * 不触发 getCommonSuperClass 类加载）。
 */
public final class Transformers implements ClassFileTransformer {

    private static final String HOOKS = "com/mcworldagent/agent/MCAHooks";
    private static final String GUIHIJACK = "com/mcworldagent/agent/GuiHijack";
    private static final String REIMPL_CONTAINERS = "com/mcworldagent/agent/modules/earlyinfdev/ReimplContainers";
    private static final String ERAMENTITIES = "com/mcworldagent/agent/modules/earlyinfdev/ReimplCore";
    private static final String REIMPL_EXPLOSION = "com/mcworldagent/agent/modules/earlyinfdev/ReimplExplosion";
    private static final String REIMPL_PICKUP = "com/mcworldagent/agent/modules/earlyinfdev/ReimplPickup";
    private static final String REIMPL_QUEUES = "com/mcworldagent/agent/modules/earlyinfdev/ReimplQueues";
    private static final String REIMPL_PLACEMENT = "com/mcworldagent/agent/modules/earlyinfdev/ReimplPlacement";

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> beingRedefined,
                            ProtectionDomain protectionDomain, byte[] classFileBuffer) {
        if (className == null) {
            return null;
        }
        MCWorldAgent.logLoad(className, loader);
        boolean isoAsmApplied = false;
        // [IsoFix 批（账本 §126）] 整类字节替换腿（先于钩组分派）：0130/0223 白名单
        // 件 RenderGlobal/EntityRenderer → 补丁资源字节直返（不走 ASM，禁改 jar 纪律
        // 的等价注入面）；disable=ISOFIX 整面关闭=纯原版。两版钩组与替换类零交集。
        if (!MCWorldAgent.disabled.contains("ISOFIX")) {
            byte[] iso = IsoFix.replacement(className);
            if (iso != null) {
                MCWorldAgent.logTransform("ISOFIX-REPLACED " + className
                        + " @" + com.mcworldagent.agent.VersionRegistry.currentVersionId());
                return iso;
            }
            // [F7 DIFF 簇实造批（账本 §131）] ASM 外科手术腿：31 件白名单（非替换腿
            // 版本）RG 加 forceUpdateAllRenderers + 宿主 grab 法原位等长改写；产出字节
            // 链入后续钩组织入（同类可共存）。形状失败=null 原字节。
            byte[] asm = IsoAsm.transform(className, classFileBuffer);
            if (asm != null) {
                MCWorldAgent.logTransform("ISOFIX-ASM-"
                        + (IsoAsm.RG_CLASS.equals(className) ? "RG" : "HOST") + " " + className
                        + " @" + com.mcworldagent.agent.VersionRegistry.currentVersionId());
                classFileBuffer = asm;
                isoAsmApplied = true;
            }
        }
        HookTargets.Target[] all = HookTargets.forClass(className);
        if (all.length == 0) {
            return isoAsmApplied ? classFileBuffer : null;
        }
        java.util.List<HookTargets.Target> enabled =
                new java.util.ArrayList<HookTargets.Target>();
        for (HookTargets.Target t : all) {
            if (!MCWorldAgent.disabled.contains(t.hookId)
                    && !MCWorldAgent.disabled.contains(className)) {
                enabled.add(t);
            }
        }
        if (enabled.isEmpty()) {
            MCWorldAgent.logTransform("SKIP-DISABLED " + className);
            return isoAsmApplied ? classFileBuffer : null;
        }
        HookTargets.Target[] targets = enabled.toArray(new HookTargets.Target[0]);
        try {
            return instrument(className, classFileBuffer, targets);
        } catch (Throwable t) {
            MCWorldAgent.logTransform("ERROR " + className + ": " + t);
            return null;
        }
    }

    private static byte[] instrument(String className, byte[] bytes, HookTargets.Target[] targets) {
        // 第一遍：指纹校验（只数方法，不读码）
        final int[] hits = new int[targets.length];
        final int[] accessMismatch = new int[targets.length];
        new ClassReader(bytes).accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc,
                                             String signature, String[] exceptions) {
                for (int i = 0; i < targets.length; i++) {
                    HookTargets.Target t = targets[i];
                    if (t.methodName.equals(name) && t.desc.equals(desc)) {
                        hits[i]++;
                        if (access != t.access) {
                            accessMismatch[i]++;
                        }
                    }
                }
                return null;
            }
        }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);

        boolean ok = true;
        for (int i = 0; i < targets.length; i++) {
            HookTargets.Target t = targets[i];
            if (hits[i] != t.expectedHits) {
                MCWorldAgent.logTransform("UNSUPPORTED " + t.label + " @ " + className
                        + ": hits=" + hits[i] + " expected=" + t.expectedHits);
                ok = false;
            } else if (accessMismatch[i] > 0) {
                MCWorldAgent.logTransform("UNSUPPORTED " + t.label + " @ " + className
                        + ": access mismatch (" + accessMismatch[i] + " method(s) flags != 0x"
                        + Integer.toHexString(t.access) + ")");
                ok = false;
            }
        }
        if (!ok) {
            return null; // 保守：整类不碰
        }

        // 第二遍：注入
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        new ClassReader(bytes).accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc,
                                             String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, desc, signature, exceptions);
                // [GateFix 批] 同方法多目标链式包裹（LOAD_WORLD+GATE 同法共存——
                // 旧形取首匹配会吞第二钩）：InjectMV 逐层外包，visitCode 内层先发射
                // =前缀序=链序；REPLACE 全弃原体不与它钩共存，命中即单独返回（L-48c 形制不变）。
                HookTargets.Target replace = null;
                java.util.List<HookTargets.Target> chain = null;
                for (HookTargets.Target t : targets) {
                    if (t.methodName.equals(name) && t.desc.equals(desc)) {
                        if (t.injectMode == HookTargets.REPLACE) {
                            replace = t;
                            break;
                        }
                        if (chain == null) {
                            chain = new java.util.ArrayList<HookTargets.Target>();
                        }
                        chain.add(t);
                    }
                }
                if (replace != null) {
                    // [L-48c] 方法体整体替换（§24 v3：GuiNameLevel 死腿随原体弃）——
                    // 原指令不转发=全弃；无分支无异常表=old verifier 合法。
                    return new ReplaceMV(mv, replace);
                }
                if (chain != null) {
                    for (HookTargets.Target t : chain) {
                        mv = new InjectMV(mv, t);
                    }
                }
                return mv;
            }
        }, 0);

        for (HookTargets.Target t : targets) {
            if (t.injectMode == HookTargets.NEW_CTOR) {
                continue; // 下面单独建方法，日志 CTOR-INJECTED
            }
            MCWorldAgent.logTransform((t.injectMode == HookTargets.REPLACE ? "REPLACED "
                    : t.injectMode == HookTargets.PREFIX_INSTALL ? "PREFIXED " : "HOOKED ")
                    + t.label + " @ " + className
                    + " [" + t.methodName + t.desc + "]");
        }

        // 受限构造器补全（NEW_CTOR，戒律唯一豁免见 HookTargets 注释）：
        // super 四指令序列，构造器先 super=verifier 合法；无分支=无 StackMapTable 新增需求。
        // [L-66 实现批，账本 §92] super 后可追加 ctorFields 常量段（逐条
        // ALOAD0/LDC/PUTFIELD，形制校验=HookTargets.parseCtorFields，
        // owner 可为任意在位父类/本类——0415 原生体逐指令等价）。
        for (HookTargets.Target t : targets) {
            if (t.injectMode != HookTargets.NEW_CTOR) {
                continue;
            }
            MethodVisitor mv = writer.visitMethod(Opcodes.ACC_PUBLIC, "<init>", t.desc, null, null);
            mv.visitCode();
            mv.visitVarInsn(Opcodes.ALOAD, 0);
            mv.visitVarInsn(Opcodes.ALOAD, 1);
            mv.visitMethodInsn(Opcodes.INVOKESPECIAL, t.superOwner, "<init>", t.desc, false);
            if (t.ctorFields != null) {
                for (String[] f : t.ctorFields) {
                    mv.visitVarInsn(Opcodes.ALOAD, 0);
                    if ("Ljava/lang/String;".equals(f[2])) {
                        mv.visitLdcInsn(f[3]);
                    } else if ("F".equals(f[2])) {
                        mv.visitLdcInsn(Float.valueOf(Float.parseFloat(f[3])));
                    } else {
                        mv.visitLdcInsn(Integer.valueOf(Integer.parseInt(f[3])));
                    }
                    mv.visitFieldInsn(Opcodes.PUTFIELD, f[0], f[1], f[2]);
                }
            }
            mv.visitInsn(Opcodes.RETURN);
            mv.visitMaxs(2, 2); // COMPUTE_MAXS 重算，此处仅占位合法
            mv.visitEnd();
            MCWorldAgent.logTransform("CTOR-INJECTED " + t.label + " @ " + className
                    + " super=" + t.superOwner
                    + (t.ctorFields != null ? " fields=" + t.ctorFields.length : ""));
        }

        byte[] out = writer.toByteArray();
        if (MCWorldAgent.dumpDir != null) {
            try {
                java.io.File f = new java.io.File(MCWorldAgent.dumpDir,
                        className.replace('/', '.') + ".class");
                java.io.FileOutputStream fos = new java.io.FileOutputStream(f);
                try {
                    fos.write(out);
                } finally {
                    fos.close();
                }
                MCWorldAgent.logTransform("DUMPED " + f.getAbsolutePath());
            } catch (Throwable t) {
                MCWorldAgent.logTransform("DUMP-ERROR " + className + ": " + t);
            }
        }
        return out;
    }

    /**
     * [L-48c] REPLACE 注入器：方法体=handler(...) 后直返，原指令全弃。
     * 发射直写 writer（基类无 delegate 时 visitXxx 空转，不能自发射）；
     * 原体后续 visit（指令/异常表/标签）落基类空转=天然不落 writer。
     * 形制按 hookId 分派（白名单 HookTargets.isReplaceKey）：
     * - GUI_ACTION：actionPerformed(GuiButton)V void，handler(this,button)。
     * - CHEST/FURNACE_ACTIVATE：blockActivated(World,III,EntityPlayer)Z，
     *   handler 透传 6 槽返回 boolean→IRETURN（[E1] 容器 GUI 腿）。
     */
    private static final class ReplaceMV extends MethodVisitor {
        private final MethodVisitor out;
        private final HookTargets.Target target;

        ReplaceMV(MethodVisitor out, HookTargets.Target target) {
            super(Opcodes.ASM9);
            this.out = out;
            this.target = target;
        }

        @Override
        public void visitCode() {
            out.visitCode();
            if (HookTargets.GUI_ACTION.equals(target.hookId)) {
                // actionPerformed(c.r)V: slot0=this slot1=button
                out.visitVarInsn(Opcodes.ALOAD, 0);
                out.visitVarInsn(Opcodes.ALOAD, 1);
                out.visitMethodInsn(Opcodes.INVOKESTATIC, GUIHIJACK, "onAction",
                        "(Ljava/lang/Object;Ljava/lang/Object;)V", false);
                out.visitInsn(Opcodes.RETURN);
            } else if (HookTargets.CHEST_ACTIVATE.equals(target.hookId)
                    || HookTargets.FURNACE_ACTIVATE.equals(target.hookId)) {
                // blockActivated(World,III,EntityPlayer)Z:
                // slot0=this slot1=World slot2/3/4=xyz(int) slot5=EntityPlayer
                out.visitVarInsn(Opcodes.ALOAD, 0);
                out.visitVarInsn(Opcodes.ALOAD, 1);
                out.visitVarInsn(Opcodes.ILOAD, 2);
                out.visitVarInsn(Opcodes.ILOAD, 3);
                out.visitVarInsn(Opcodes.ILOAD, 4);
                out.visitVarInsn(Opcodes.ALOAD, 5);
                out.visitMethodInsn(Opcodes.INVOKESTATIC, REIMPL_CONTAINERS,
                        HookTargets.CHEST_ACTIVATE.equals(target.hookId)
                                ? "onChestActivate" : "onFurnaceActivate",
                        "(Ljava/lang/Object;Ljava/lang/Object;IIILjava/lang/Object;)Z", false);
                out.visitInsn(Opcodes.IRETURN);
            } else if (HookTargets.RENDER_ENTITIES.equals(target.hookId)) {
                // renderEntities(Vec3D,Frustum,F)V：slot0=this(RenderGlobal) slot1=相机
                // Vec3D slot2=Frustrum slot3=partialTick——视锥裁剪腿需全参（§52 E/I 对账）
                out.visitVarInsn(Opcodes.ALOAD, 0);
                out.visitVarInsn(Opcodes.ALOAD, 1);
                out.visitVarInsn(Opcodes.ALOAD, 2);
                out.visitVarInsn(Opcodes.FLOAD, 3);
                out.visitMethodInsn(Opcodes.INVOKESTATIC, ERAMENTITIES, "renderEra",
                        "(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;F)V", false);
                out.visitInsn(Opcodes.RETURN);
            } else if (HookTargets.ITEM_PLACE.equals(target.hookId)) {
                // onItemUse(ItemStack,World,IIII)Z：slot0=this(ItemBlock) slot1=ItemStack
                // slot2=World slot3/4/5=xyz slot6=side（[§52 放置腿] 原体复刻+占用门）
                out.visitVarInsn(Opcodes.ALOAD, 0);
                out.visitVarInsn(Opcodes.ALOAD, 1);
                out.visitVarInsn(Opcodes.ALOAD, 2);
                out.visitVarInsn(Opcodes.ILOAD, 3);
                out.visitVarInsn(Opcodes.ILOAD, 4);
                out.visitVarInsn(Opcodes.ILOAD, 5);
                out.visitVarInsn(Opcodes.ILOAD, 6);
                out.visitMethodInsn(Opcodes.INVOKESTATIC, REIMPL_PLACEMENT, "place",
                        "(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;IIII)Z", false);
                out.visitInsn(Opcodes.IRETURN);
            } else if (HookTargets.BLOCK_DROP.equals(target.hookId)) {
                // dropBlockAsItem(World,IIII)V：slot0=this(Block) slot1=World
                // slot2/3/4/5=xyz+meta（[§52 掉落腿] 原体孤儿件复刻+入双轨）
                out.visitVarInsn(Opcodes.ALOAD, 0);
                out.visitVarInsn(Opcodes.ALOAD, 1);
                out.visitVarInsn(Opcodes.ILOAD, 2);
                out.visitVarInsn(Opcodes.ILOAD, 3);
                out.visitVarInsn(Opcodes.ILOAD, 4);
                out.visitVarInsn(Opcodes.ILOAD, 5);
                out.visitMethodInsn(Opcodes.INVOKESTATIC, REIMPL_EXPLOSION, "blockDrop",
                        "(Ljava/lang/Object;Ljava/lang/Object;IIII)V", false);
                out.visitInsn(Opcodes.RETURN);
            } else if (HookTargets.PLAYER_DROP.equals(target.hookId)) {
                // dropPlayerItemWithRandomChoice(ItemStack,Z)V：slot0=this(EntityPlayer)
                // slot1=ItemStack slot2=boolean（[§52 Q 丢弃腿] 孤儿件复刻+入双轨）
                out.visitVarInsn(Opcodes.ALOAD, 0);
                out.visitVarInsn(Opcodes.ALOAD, 1);
                out.visitVarInsn(Opcodes.ILOAD, 2);
                out.visitMethodInsn(Opcodes.INVOKESTATIC, REIMPL_EXPLOSION, "playerDrop",
                        "(Ljava/lang/Object;Ljava/lang/Object;Z)V", false);
                out.visitInsn(Opcodes.RETURN);
            } else {
                throw new IllegalStateException("unknown replace hook " + target.hookId);
            }
        }

        @Override
        public void visitMaxs(int maxStack, int maxLocals) {
            out.visitMaxs(6, 6); // COMPUTE_MAXS 重算，占位合法
        }

        @Override
        public void visitEnd() {
            out.visitEnd();
        }
    }

    /** 单方法注入器：按 hookId dispatch。 */
    private static final class InjectMV extends MethodVisitor {
        private final HookTargets.Target target;

        InjectMV(MethodVisitor mv, HookTargets.Target target) {
            super(Opcodes.ASM9, mv);
            this.target = target;
        }

        @Override
        public void visitCode() {
            super.visitCode();
            if (target.injectMode == HookTargets.PREFIX_INSTALL) {
                // [GateFix 批] setLevel theWorld 闸旁路：ALOAD_0(this=mc)/ALOAD_1(World
                // 实参)/PUTFIELD(className, gateField, desc 参型) 零回调零分支——
                // 形制前提=fromTable 门 isSingleRefVoid（desc=(Lxxx;)V 单引用参）。
                String worldType = target.desc.substring(1, target.desc.length() - 2);
                mv.visitVarInsn(Opcodes.ALOAD, 0);
                mv.visitVarInsn(Opcodes.ALOAD, 1);
                mv.visitFieldInsn(Opcodes.PUTFIELD, target.className, target.gateField, worldType);
                return;
            }
            if (target.injectMode == HookTargets.ENTRY
                    || target.injectMode == HookTargets.ENTRY_AND_RESULT) {
                switch (target.hookId) {
                    case HookTargets.SAVE_WORLD:
                        if (target.desc.indexOf("Ljava/io/OutputStream;") >= 0) {
                            // [Indev 批1] LevelLoader.a(World,OutputStream)V 实例法：
                            // slot0=this loader，slot1=World 实参（非 this！）——ALOAD 1。
                            mv.visitVarInsn(Opcodes.ALOAD, 1);
                            mv.visitInsn(Opcodes.ICONST_0);
                            mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onSaveWorld",
                                    "(Ljava/lang/Object;Z)V", false);
                            break;
                        }
                        mv.visitVarInsn(Opcodes.ALOAD, 0);
                        if (target.desc.startsWith("(Z")) {
                            // 0327 (Z)V / 旧 0629 本体钉 (ZLiw;)V：slot0=this slot1=boolean
                            mv.visitVarInsn(Opcodes.ILOAD, 1);
                        } else {
                            // 0618 ()V / 0629 包装 (Liw;)V（el0629-2 翻案：钩回挂 public 包装）——
                            // 无布尔参，indirect 观察位=常量 0（false）
                            mv.visitInsn(Opcodes.ICONST_0);
                        }
                        mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onSaveWorld",
                                "(Ljava/lang/Object;Z)V", false);
                        break;
                    case HookTargets.WORLD_CTOR: // <init>(File,String): slot1=File（引用槽合法，slot0=this 构造期不可作实参）
                        mv.visitVarInsn(Opcodes.ALOAD, 1);
                        mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onWorldDir",
                                "(Ljava/io/File;)V", false);
                        break;
                    case HookTargets.LOAD_WORLD: // 0618 a(World,String): slot1=已构造世界实参（a3-0618-1 实锤）
                        mv.visitVarInsn(Opcodes.ALOAD, 1);
                        mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onWorldLoaded",
                                "(Ljava/lang/Object;)V", false);
                        break;
                    case HookTargets.RUN_TICK: // ()V
                        // [Indev 批1] 实参改 this=全代 RUN_TICK 宿主均为 Minecraft 实例法
                        // （0327 client.d/0618/era/beta 全同）——onTick(Object) 缓存
                        // capturedMinecraft，供 save/load op 的 PlayerLoader 腿取 mc。
                        mv.visitVarInsn(Opcodes.ALOAD, 0);
                        mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onTick",
                                "(Ljava/lang/Object;)V", false);
                        break;
                    case HookTargets.GEN_SEED: // [Indev 批1] LevelGenerator.generate(String,III)
                        // ENTRY：slot0=this(LevelGenerator)，slot1..4=形参（name+尺寸三 int——
                        // [种子持久化批 §128] 随捕入索引值，零指纹成本）；
                        // onGenerateEnter 读 rand 字段捕原始种子。
                        mv.visitVarInsn(Opcodes.ALOAD, 0);
                        mv.visitVarInsn(Opcodes.ALOAD, 1);
                        mv.visitVarInsn(Opcodes.ILOAD, 2);
                        mv.visitVarInsn(Opcodes.ILOAD, 3);
                        mv.visitVarInsn(Opcodes.ILOAD, 4);
                        mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onGenerateEnter",
                                "(Ljava/lang/Object;Ljava/lang/String;III)V", false);
                        break;
                    case HookTargets.ERA_WORLD_TICK: // [§52 修复批] World.d()V ENTRY：
                        // slot0=this World 直传（暂停门=原版调用点自带，零反射）。
                        mv.visitVarInsn(Opcodes.ALOAD, 0);
                        mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onEraWorldTick",
                                "(Ljava/lang/Object;)V", false);
                        break;
                    case HookTargets.SESSION_PING: // [L-38] 0321 心跳 worker static b(Minecraft)V：
                        // slot0=mc 实参直传（E=ticksRan 本地续租，案卷 §31）
                        mv.visitVarInsn(Opcodes.ALOAD, 0);
                        mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onSessionPing",
                                "(Ljava/lang/Object;)V", false);
                        break;
                    case HookTargets.LOAD_CHUNK: // (II)LChunk;: slot1=x slot2=z
                        mv.visitVarInsn(Opcodes.ILOAD, 1);
                        mv.visitVarInsn(Opcodes.ILOAD, 2);
                        mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onLoadChunkEnter", "(II)V", false);
                        break;
                    case HookTargets.GUI_SCREEN: // GuiLoadLevel.updateScreen()V：首帧喂五槽
                        mv.visitVarInsn(Opcodes.ALOAD, 0);
                        mv.visitMethodInsn(Opcodes.INVOKESTATIC, GUIHIJACK, "onScreenTick",
                                "(Ljava/lang/Object;)V", false);
                        break;
                    case HookTargets.GEN_HEIGHT: // ()V
                        mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onGenerateHeightMap", "()V", false);
                        break;
                    default:
                        throw new IllegalStateException("unknown entry hook " + target.hookId);
                }
            }
        }

        @Override
        public void visitInsn(int opcode) {
            if (opcode == Opcodes.RETURN && target.injectMode == HookTargets.EXIT) {
                // EXIT 观察钩：RETURN 前注入，对称压弹栈深不变；多 RETURN 逐个注入幂等。
                if (target.hookId == HookTargets.LOAD_WORLD) {
                    // 判决 B 修订（2026-11-18 el181-4 活体实测）：3 参 changeWorld 改挂 EXIT——
                    // ENTRY 捕获会被方法体首行 f.a(s) 存旧世界经 onSaveWorld 把捕获切回旧界
                    //（进界 34ms 后 SWITCHED 回主界实锤）；EXIT 在存界+addEntity 完成后捕获，
                    // 双向终态=新世界。ALOAD 1=slot1 World 实参（a(null,...) 清场走 null 守卫）。
                    mv.visitVarInsn(Opcodes.ALOAD, 1);
                    mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onWorldLoaded",
                            "(Ljava/lang/Object;)V", false);
                } else if (HookTargets.ERA_ITEM_PICKUP.equals(target.hookId)) {
                    // [§52 修复批三·拾取腿] EntityItem.a_() 尾=this 入 onItemTick
                    // （盒碰撞+入包，实体自身 tick 内=MC 原生形制）。
                    mv.visitVarInsn(Opcodes.ALOAD, 0);
                    mv.visitMethodInsn(Opcodes.INVOKESTATIC, REIMPL_PICKUP, "onItemTick",
                            "(Ljava/lang/Object;)V", false);
                } else if (HookTargets.ERA_ARROW_ADD.equals(target.hookId)) {
                    // [§52 修复批四·箭孤儿腿] EntityArrow(World,EntityLiving) ctor 尾
                    // =this 入 onArrowBorn（era 骷髅/玩家弓 new 箭从不入世界=孤儿件；
                    // tick 尾统一入双轨，循环内 register=苦力怕 CME 坑）。
                    mv.visitVarInsn(Opcodes.ALOAD, 0);
                    mv.visitMethodInsn(Opcodes.INVOKESTATIC, REIMPL_QUEUES, "onArrowBorn",
                            "(Ljava/lang/Object;)V", false);
                } else if (HookTargets.ERA_CREEPER_BOOM.equals(target.hookId)) {
                    // [§52 修复批四·0316 苦力怕] EntityCreeper.attackEntity 尾=this 入
                    // onCreeperBoom（引信死件收账，World.a() tick 外排空=原生列 CME 防）。
                    // 漏支=RETURN 落 else 走 onHud(creeper)→IAE→hudBroken 杀 HUD（活测实锤）。
                    mv.visitVarInsn(Opcodes.ALOAD, 0);
                    mv.visitMethodInsn(Opcodes.INVOKESTATIC, REIMPL_QUEUES, "onCreeperBoom",
                            "(Ljava/lang/Object;)V", false);
                } else {
                    mv.visitVarInsn(Opcodes.ALOAD, 0);
                    mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onHud",
                            "(Ljava/lang/Object;)V", false);
                }
            } else if (opcode == Opcodes.ARETURN
                    && target.injectMode == HookTargets.ENTRY_AND_RESULT) {
                if (HookTargets.LOAD_CHUNK.equals(target.hookId)) {
                    mv.visitInsn(Opcodes.DUP);
                    mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onLoadChunkResult",
                            "(Ljava/lang/Object;)V", false);
                } else if (HookTargets.GEN_SEED.equals(target.hookId)) {
                    // [Indev 批1] generate ARETURN=World 返回值，DUP 入 onGenerateResult
                    // 绑 (seed,world) 对（seedInfo/getinfo 消费；盘载世界无对=返 null）。
                    mv.visitInsn(Opcodes.DUP);
                    mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onGenerateResult",
                            "(Ljava/lang/Object;)V", false);
                } else {
                    throw new IllegalStateException("unknown areturn hook " + target.hookId);
                }
            }
            super.visitInsn(opcode);
        }
    }
}
