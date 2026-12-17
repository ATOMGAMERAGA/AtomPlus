package dev.atomvyn.atomplus.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.MethodInsnNode
import org.objectweb.asm.tree.MethodNode
import dev.atomvyn.atomplus.mixin.AtomPlusMixinPlugin

class SodiumWriterPrefixTest {
    private val writer = "net/caffeinemc/mods/sodium/api/vertex/buffer/VertexBufferWriter"

    @Test
    fun `only writer calls missing from Sodium are prefixed, and only once across repeated mixin applications`() {
        val calls = listOf(
            MethodInsnNode(Opcodes.INVOKESTATIC, writer, "tryOf", "()V", true),
            MethodInsnNode(Opcodes.INVOKEINTERFACE, writer, "push", "()V", true),
            MethodInsnNode(Opcodes.INVOKEINTERFACE, writer, "sodium\$canUseIntrinsics", "()V", true),
            MethodInsnNode(Opcodes.INVOKESTATIC, writer, "copyInto", "()V", true),
            MethodInsnNode(Opcodes.INVOKEVIRTUAL, "org/lwjgl/system/MemoryStack", "push", "()V", false),
        )
        val sodiumMethods = setOf("tryOf", "sodium\$push", "sodium\$canUseIntrinsics", "copyInto")
        val target = ClassNode().apply {
            methods.add(MethodNode(Opcodes.ACC_STATIC, "render", "()V", null, null).apply { calls.forEach(instructions::add) })
        }

        repeat(2) { AtomPlusMixinPlugin.prefixSodiumWriterCalls(target, sodiumMethods) }

        assertEquals(listOf("tryOf", "sodium\$push", "sodium\$canUseIntrinsics", "copyInto", "push"), calls.map { it.name })
    }
}
