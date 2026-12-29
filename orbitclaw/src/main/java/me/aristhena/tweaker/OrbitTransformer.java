package me.aristhena.tweaker;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.AdviceAdapter;

public class OrbitTransformer implements IClassTransformer {

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null) return null;

        switch (transformedName) {
            case "net.minecraft.client.Minecraft":
                return patchMinecraft(bytes);
            case "net.minecraft.client.entity.EntityPlayerSP":
                return patchEntityPlayer(bytes);
            case "net.minecraft.network.NetworkManager":
                return patchNetworkManager(bytes);
        }
        return bytes;
    }

    private byte[] patchMinecraft(byte[] bytes) {
        ClassReader cr = new ClassReader(bytes);
        ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_FRAMES);

        cr.accept(new ClassVisitor(Opcodes.ASM5, cw) {
            @Override
            public MethodVisitor visitMethod(int access, String name,
                    String desc, String sig, String[] ex) {
                MethodVisitor mv = super.visitMethod(access, name, desc, sig, ex);
                // runGameLoop — обфусцированное имя func_71411_J
                if ((name.equals("runGameLoop") || name.equals("func_71411_J"))
                        && desc.equals("()V")) {
                    return new AdviceAdapter(Opcodes.ASM5, mv, access, name, desc) {
                        private boolean injected = false;
                        @Override
                        protected void onMethodEnter() {
                            if (!injected) {
                                injected = true;
                                mv.visitMethodInsn(Opcodes.INVOKESTATIC,
                                        "me/aristhena/tweaker/OrbitHook",
                                        "onGameLoop", "()V", false);
                            }
                        }
                    };
                }
                return mv;
            }
        }, ClassReader.EXPAND_FRAMES);

        return cw.toByteArray();
    }

    private byte[] patchEntityPlayer(byte[] bytes) {
        ClassReader cr = new ClassReader(bytes);
        ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_FRAMES);

        cr.accept(new ClassVisitor(Opcodes.ASM5, cw) {
            @Override
            public MethodVisitor visitMethod(int access, String name,
                    String desc, String sig, String[] ex) {
                MethodVisitor mv = super.visitMethod(access, name, desc, sig, ex);
                // onLivingUpdate — обфусцированное func_70636_d
                if ((name.equals("onLivingUpdate") || name.equals("func_70636_d"))
                        && desc.equals("()V")) {
                    return new AdviceAdapter(Opcodes.ASM5, mv, access, name, desc) {
                        @Override
                        protected void onMethodEnter() {
                            mv.visitMethodInsn(Opcodes.INVOKESTATIC,
                                    "me/aristhena/tweaker/OrbitHook",
                                    "onPlayerUpdate", "()V", false);
                        }
                    };
                }
                return mv;
            }
        }, ClassReader.EXPAND_FRAMES);

        return cw.toByteArray();
    }

    private byte[] patchNetworkManager(byte[] bytes) {
        ClassReader cr = new ClassReader(bytes);
        ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_FRAMES);

        cr.accept(new ClassVisitor(Opcodes.ASM5, cw) {
            @Override
            public MethodVisitor visitMethod(int access, String name,
                    String desc, String sig, String[] ex) {
                MethodVisitor mv = super.visitMethod(access, name, desc, sig, ex);
                // sendPacket — обфусцированное func_179290_a
                if (name.equals("sendPacket") || name.equals("func_179290_a")) {
                    return new AdviceAdapter(Opcodes.ASM5, mv, access, name, desc) {
                        @Override
                        protected void onMethodEnter() {
                            mv.visitVarInsn(Opcodes.ALOAD, 1);
                            mv.visitMethodInsn(Opcodes.INVOKESTATIC,
                                    "me/aristhena/tweaker/OrbitHook",
                                    "onSendPacket",
                                    "(Lnet/minecraft/network/Packet;)Z",
                                    false);
                            Label skip = new Label();
                            mv.visitJumpInsn(Opcodes.IFEQ, skip);
                            mv.visitInsn(Opcodes.RETURN);
                            mv.visitLabel(skip);
                        }
                    };
                }
                return mv;
            }
        }, ClassReader.EXPAND_FRAMES);

        return cw.toByteArray();
    }
}